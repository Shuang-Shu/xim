package engine.state;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.UnaryOperator;

public class AtomicState<T> extends BufferedState<T> {
    private final Queue<UnaryOperator<T>> pendingOps = new ConcurrentLinkedQueue<>();

    public AtomicState(T data) {
        super(data);
    }

    public void set(T newValue) {
        pendingOps.add(old -> newValue);
    }

    public void update(UnaryOperator<T> updater) {
        pendingOps.add(updater);
    }

    @Override
    public void commit() {
        while (!pendingOps.isEmpty()) {
            UnaryOperator<T> op = pendingOps.poll();
            op.apply(data); 
        }
    }
}
