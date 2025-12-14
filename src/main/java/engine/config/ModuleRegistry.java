package engine.config;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class ModuleRegistry {
    private static final Map<String, Supplier<Object>> registry = new HashMap<>();

    public static void register(String typeName, Supplier<Object> factory) {
        registry.put(typeName, factory);
    }

    public static Object create(String typeName) {
        return registry.get(typeName).get();
    }
}
