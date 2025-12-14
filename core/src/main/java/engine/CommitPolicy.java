package engine;

/**
 * 状态提交策略
 */
public enum CommitPolicy {
    /**
     * 串行提交 (默认)
     * 优点：绝对线程安全，确定性强 (Determinism)。
     * 缺点：对于大量状态更新，速度受限于单核性能。
     */
    SERIAL,

    /**
     * 并行提交
     * 优点：利用多核 CPU 加速状态写入。
     * 缺点：必须确保不同 State 之间没有共享的可变数据，否则会发生竞态。
     */
    PARALLEL
}
