package engine.chunk;

import engine.BaseContext;
import engine.SimNode;
import engine.state.AtomicState;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public abstract class AbstractChunkNode<T, C> implements SimNode<C> {
    public static class ChunkData<E> {
        public final List<E> items = new ArrayList<>();
    }

    protected final int chunkId;
    // 修正泛型类型
    protected AtomicState<ChunkData<T>> state;

    public AbstractChunkNode(int chunkId) {
        this.chunkId = chunkId;
    }

    public void init(BaseContext ctx) {
        this.state = ctx.createState(new ChunkData<>());
    }

    public void addDirectly(T item) {
        state.get().items.add(item);
    }

    public void schedule(Consumer<List<T>> action) {
        // === 修复点 ===
        // AtomicState.update 需要 UnaryOperator (T -> T)
        // 所以必须先执行 action (副作用)，然后返回 data
        state.update(data -> {
            action.accept(data.items);
            return data;
        });
    }

    public List<T> getReadOnlyItems() {
        return state.get().items;
    }
}
