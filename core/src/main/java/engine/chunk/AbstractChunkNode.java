package engine.chunk;

import engine.BaseContext;
import engine.SimNode;
import engine.state.BufferedState;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public abstract class AbstractChunkNode<T, C> implements SimNode<C> {
    public static class ChunkData<E> {
        public final List<E> items = new ArrayList<>();
    }

    protected final int chunkId;
    protected BufferedState<ChunkData<T>> state;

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
        state.modify(data -> action.accept(data.items));
    }

    public List<T> getReadOnlyItems() {
        return state.get().items;
    }
}
