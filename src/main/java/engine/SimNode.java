package engine;

public interface SimNode<T> {
    default void onStart(T ctx) {
    }

    void onTick(T ctx);
}
