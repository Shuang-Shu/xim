package engine.state;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;

public class BufferedState<T> implements Committable {
    private final T data;
    private final Queue<Consumer<T>> pendingMutations = new ConcurrentLinkedQueue<>();

    public BufferedState(T data) {
        this.data = data;
    }

    public T get() {
        return data;
    }

    public void modify(Consumer<T> mutation) {
        pendingMutations.add(mutation);
    }

    @Override
    public void commit() {
        while (!pendingMutations.isEmpty())
            pendingMutations.poll().accept(data);
    }
}
