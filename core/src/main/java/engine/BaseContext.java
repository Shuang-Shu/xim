package engine;

import engine.state.BufferedState;
import engine.state.Committable;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public abstract class BaseContext {
    private long tick;
    private final List<Committable> managedStates = new CopyOnWriteArrayList<>();

    public <T> BufferedState<T> createState(T data) {
        BufferedState<T> state = new BufferedState<>(data);
        managedStates.add(state);
        return state;
    }

    public List<Committable> getAllStates() {
        return managedStates;
    }

    public void setTick(long tick) {
        this.tick = tick;
    }

    public long getTick() {
        return tick;
    }
}
