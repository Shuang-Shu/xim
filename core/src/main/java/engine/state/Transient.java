package engine.state;

/**
 * 标记接口：代表具有瞬态生命周期的组件。
 * 引擎会在每一帧的开始自动调用 reset()。
 */
public interface Transient {
    void reset();
}
