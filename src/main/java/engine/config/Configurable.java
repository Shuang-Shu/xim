package engine.config;

import engine.BaseContext;
import java.util.Map;

public interface Configurable<T extends BaseContext> {
    void configure(T ctx, Map<String, Object> params);
}
