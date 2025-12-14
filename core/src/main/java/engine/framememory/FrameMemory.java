package engine.framememory;

import engine.BaseContext;
import engine.config.Configurable;
import engine.state.AtomicState;
import engine.state.Transient; // Added

import java.util.ArrayList;
import java.util.List;

/**
 * FrameMemory (帧内存)
 * 核心组件：提供帧生命周期内的瞬态数据存储。
 * * 修改：
 * 1. 实现了 Transient 接口，引擎会自动调用 reset()。
 * 2. 移除了 SimNode 接口，因为它不需要参与 Pipeline 调度了。
 */
public class FrameMemory<T> implements Configurable<BaseContext, Object>, Transient {

    public static class MemoryData<E> {
        public final List<E> items = new ArrayList<>();
    }

    private AtomicState<MemoryData<T>> state;

    @Override
    public Class<Object> getConfigClass() {
        return Object.class;
    }

    @Override
    public void configure(BaseContext ctx, Object config) {
        this.state = ctx.createState(new MemoryData<>());
        // 关键：把自己注册为瞬态组件，交给 Context/Engine 托管生命周期
        ctx.registerTransient(this);
    }

    public void post(T item) {
        state.update(data -> {
            data.items.add(item);
            return data;
        });
    }

    public List<T> readAll() {
        return state.get().items;
    }

    // 由 Engine 在 System Phase 自动调用
    @Override
    public void reset() {
        state.update(data -> {
            data.items.clear();
            return data;
        });
    }
}
