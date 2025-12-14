package engine.state;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.BiConsumer;

/**
 * 模式 2: 意图-仲裁模式
 * 
 * @param <T> 状态数据类型
 * @param <C> 命令/意图类型
 */
public class ConflictState<T, C extends Command> extends BufferedState<T> {

    private final Queue<C> pendingCommands = new ConcurrentLinkedQueue<>();
    private final BiConsumer<T, List<C>> resolver;

    /**
     * 构造时必须提供仲裁逻辑 (Resolver)，这强制用户思考如何处理冲突
     */
    public ConflictState(T data, BiConsumer<T, List<C>> resolver) {
        super(data);
        this.resolver = resolver;
    }

    /**
     * IDE 感知：用户只能看到 propose，无法直接 set。
     * 这强制用户意识到：“我只是在提建议”。
     */
    public void propose(C command) {
        pendingCommands.add(command);
    }

    @Override
    public void commit() {
        if (pendingCommands.isEmpty())
            return;

        // 1. 收集所有意图
        List<C> batch = new ArrayList<>();
        while (!pendingCommands.isEmpty()) {
            batch.add(pendingCommands.poll());
        }

        // 2. 确定性仲裁 (Resolver 内部应当进行排序)
        resolver.accept(data, batch);
    }
}
