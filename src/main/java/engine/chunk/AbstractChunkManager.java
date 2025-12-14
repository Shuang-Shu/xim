package engine.chunk;

import engine.BaseContext;
import engine.SimEngine;
import engine.config.Configurable;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Stream;

public abstract class AbstractChunkManager<T, C> implements Configurable<BaseContext> {
    protected int chunkSize = 50;
    protected final List<AbstractChunkNode<T, C>> chunks = new ArrayList<>();

    protected abstract AbstractChunkNode<T, C> createChunk(int id);

    public AbstractChunkManager(int size) {
        this.chunkSize = size;
    }

    public void init(BaseContext ctx, int totalCapacity) {
        int count = (totalCapacity + chunkSize - 1) / chunkSize;
        for (int i = 0; i < count; i++) {
            var chunk = createChunk(i);
            chunk.init(ctx);
            chunks.add(chunk);
        }
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    public SimEngine<?>.TaskHandle addTo(SimEngine<?> engine) {
        return ((SimEngine) engine).planGroup(chunks);
    }

    public void sendCommand(int globalId, Consumer<T> action) {
        int chunkIdx = globalId / chunkSize;
        if (chunkIdx >= 0 && chunkIdx < chunks.size()) {
            int localIdx = globalId % chunkSize;
            chunks.get(chunkIdx).schedule(list -> {
                if (localIdx < list.size())
                    action.accept(list.get(localIdx));
            });
        }
    }

    public Stream<T> stream() {
        return chunks.stream().flatMap(c -> c.getReadOnlyItems().stream());
    }
}
