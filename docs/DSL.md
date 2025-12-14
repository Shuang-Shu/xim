# PedSim Framework v1.0 开发规范指南

## 1. 系统概述 (System Overview)

PedSim 是一个**高并发**、**确定性**的离散事件仿真引擎。它采用 **双缓冲 (Double Buffering)** 和 **DAG (有向无环图)** 调度机制，将计算分为两个阶段，从而在保证线程安全的前提下最大化并行度。

### 核心循环 (The Game Loop)
每一帧 (Tick) 严格遵循以下流程：

1.  **Phase 1: Logic (并行计算)**
    * 所有模块 (`SimNode`) 根据**只读**的当前状态，计算下一步行为。
    * **禁止**直接修改共享数据。
    * **允许**生成修改指令 (Mutation Command) 并存入缓冲区。
2.  **Phase 2: Commit (并行提交)**
    * 系统处理所有缓冲区的指令，更新状态。
    * 此阶段完成后，下一帧可见更新后的数据。

---

## 2. 配置规范 (DSL Specification)

框架采用 **JSON** 作为配置语言，文件路径默认为 `config/sim_config.json`。

### 2.1 配置文件结构
配置文件由三个核心部分组成：

```json
{
  "settings": { ... },  // 全局环境设置
  "modules":  [ ... ],  // 实体注册表 (定义有哪些对象)
  "pipeline": [ ... ]   // 执行工作流 (定义执行顺序和依赖)
}
```

### 2.2 字段详解

#### A. `settings`

| 字段名  | 类型    | 必填 | 说明                        |
| :------ | :------ | :--- | :-------------------------- |
| `ticks` | Integer | 否   | 模拟运行的总帧数。默认 10。 |

#### B. `modules` (注册表)

定义仿真中存在的实体（网格、人群、控制器等）。

| 字段名   | 类型   | 说明                                                                            |
| :------- | :----- | :------------------------------------------------------------------------------ |
| `id`     | String | **[必填]** 唯一标识符，用于在 pipeline 中引用。                                 |
| `type`   | String | **[必填]** 类名映射键值。需在 Java Main 中通过 `ModuleRegistry.register` 注册。 |
| `params` | Object | **[可选]** 传递给 `configure()` 方法的键值对参数。                              |

**示例：**
```json
{
  "id": "my_grid",
  "type": "Grid",
  "params": {
    "width": 100,
    "height": 100
  }
}
```

#### C. `pipeline` (工作流 DAG)

定义模块的执行顺序。引擎会自动构建并行调度图。

| 字段名  | 类型           | 说明                                                                          |
| :------ | :------------- | :---------------------------------------------------------------------------- |
| `run`   | String         | **[必填]** 引用 `modules` 列表中的 `id`。                                     |
| `after` | List\<String\> | **[可选]** 依赖列表。只有当列表中的所有模块执行完毕后，当前模块才会开始执行。 |

**示例：**
```json
{
  "run": "crowd_group_A",
  "after": ["my_grid", "traffic_signals"]
}
```

---

## 3. 开发指南 (Developer Guide)

### 3.1 编写新模块 (Module)

一个标准的模块通常需要实现以下接口：

1.  **`SimNode<MyContext>`**: 参与仿真循环，实现 `onTick`。
2.  **`Configurable<MyContext>`**: 支持 JSON 参数配置。

**模板代码：**

```java
public class MyModule implements SimNode<MyContext>, Configurable<MyContext> {
    
    // 1. 定义状态 (必须使用 BufferedState 包装以支持并发)
    private BufferedState<MyData> state;

    // 2. 接收配置 (Configurable 接口)
    @Override
    public void configure(MyContext ctx, Map<String, Object> params) {
        int val = (int) params.getOrDefault("initialValue", 0);
        this.state = ctx.createState(new MyData(val));
    }

    // 3. 业务逻辑 (Phase 1)
    @Override
    public void onTick(MyContext ctx) {
        // 读取数据 (Safe - 任何线程都可以读)
        int currentVal = state.get().value;
        
        // 写入数据 (Safe - 必须使用 modify 提交指令)
        // 注意：Lambda 内的代码会在 Phase 2 (Commit) 串行执行
        state.modify(data -> {
            data.value = currentVal + 1; 
        });
    }
}
```

### 3.2 上下文注入 (Context Wiring)

框架支持**基于反射的自动注入**。你不需要手动将模块实例传递给 Context，只需遵循命名约定。

**注入规则：**
`ConfigLoader` 会扫描 `Context` 类中的所有方法：
* 方法名必须以 `set` 或 `add` 开头。
* 方法必须只有一个参数。
* 如果配置中创建的模块实例是该参数类型的子类，则自动调用该方法。

**示例：**

```java
// 用户定义的上下文
public class MyContext extends BaseContext {
    private GridModule grid;
    private List<PedModule> peds = new ArrayList<>();
    
    // 匹配规则：instance instanceof GridModule
    public void setGrid(GridModule g) { 
        this.grid = g; 
    }

    // 匹配规则：instance instanceof PedModule
    public void addPed(PedModule p) {
        this.peds.add(p);
    }
}
```

### 3.3 大规模群体 (Chunking)

对于海量智能体（如 10万+ 行人），**不要**使用普通的 `SimNode`。请继承 `AbstractChunkManager`。

**机制：**
* `ChunkManager` 负责数据的逻辑分片。
* `ChunkNode` 是实际执行的计算单元。
* 在 `pipeline` 配置中只需引用 Manager 的 ID，框架会自动展开所有分片并行调度。

**实现步骤：**
1.  定义 `Chunk` 类继承 `AbstractChunkNode`。
2.  定义 `Manager` 类继承 `AbstractChunkManager`。
3.  在 `Manager` 中实现 `createChunk` 工厂方法。

---

## 4. 最佳实践 (Best Practices)

### ✅ DOs (推荐做法)
1.  **读写分离 (Interface Segregation)**：
    * 将模块能力拆分为 `Readable` (只读) 和 `Writable` (只写) 接口。
    * Context 对外暴露 `Readable`，对内持有 `Writable`。
2.  **依赖注入 (DI)**：
    * 在 `Main.java` 中注册所有模块工厂 (`ModuleRegistry`)。
    * 让 `sim_config.json` 决定实例化逻辑和参数。
3.  **使用 DSL 编排**：
    * 避免在 Java 代码中硬编码 `engine.addNode`。
    * 利用 JSON 的 `after` 字段显式定义 DAG。

### ❌ DON'Ts (禁止做法)
1.  **禁止直接修改状态**：
    * 错误：`agent.x = 5;` (在 `onTick` 中)
    * 正确：`state.modify(data -> data.agents.get(id).x = 5);`
2.  **避免循环依赖**：
    * 在 `pipeline` 配置中不要出现 A after B 且 B after A，这会导致死锁或初始化报错。
3.  **不要在 Tick 中创建大对象**：
    * `onTick` 每秒可能运行 60 次，避免高频 GC。使用对象池或基本数据类型数组。

---

## 5. 快速开始 (Quick Start)

1.  **定义上下文**：创建 `MyContext extends BaseContext` 并添加 setter/adder 方法。
2.  **实现模块**：编写 `GridModule`, `PedModule` 等业务类。
3.  **注册工厂**：在 `Main` 中调用 `ModuleRegistry.register("Type", Factory)`.
4.  **编写配置**：在 `config/sim_config.json` 中组装业务逻辑。
5.  **运行**：`ConfigLoader.loadAndRun("config/sim_config.json", new MyContext())`.