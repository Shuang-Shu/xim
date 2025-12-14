package engine.state;

public abstract class BufferedState<T> implements Committable {
    protected final T data;

    public BufferedState(T data) {
        this.data = data;
    }

    public T get() {
        return data;
    }
    
    @Override
    public abstract void commit();
}
