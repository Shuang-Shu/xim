package engine.config;

import engine.BaseContext;

/**
 * @param <T> 上下文类型
 * @param <C> 配置类类型 (POJO)
 */
public interface Configurable<T extends BaseContext, C> {
    /**
     * 返回配置类的 Class 对象，用于反序列化
     */
    Class<C> getConfigClass();

    /**
     * 接收解析好的配置对象
     */
    void configure(T ctx, C config);
}
