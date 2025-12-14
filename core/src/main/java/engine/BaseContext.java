package engine;

import engine.state.*;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;

public abstract class BaseContext {
    private long tick;
    // 管理所有状态提交
    private final List<Committable> managedStates = new CopyOnWriteArrayList<>();
    // 管理所有瞬态重置
    private final List<Transient> transientComponents = new CopyOnWriteArrayList<>();

    // === 工厂方法 ===

    public <T> AtomicState<T> createState(T data) {
        AtomicState<T> state = new AtomicState<>(data);
        managedStates.add(state);
        return state;
    }

    public <T, C extends Command> ConflictState<T, C> createConflictState(T data, BiConsumer<T, List<C>> resolver) {
        ConflictState<T, C> state = new ConflictState<>(data, resolver);
        managedStates.add(state);
        return state;
    }

    // === 核心新增：注册瞬态组件 ===
    public void registerTransient(Transient t) {
        transientComponents.add(t);
    }

    public List<Committable> getAllStates() {
        return managedStates;
    }

    public List<Transient> getAllTransients() {
        return transientComponents;
    }

    public void setTick(long tick) {
        this.tick = tick;
    }

    public long getTick() {
        return tick;
    }
}
