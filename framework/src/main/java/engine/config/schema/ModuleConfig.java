package engine.config.schema;

import java.util.Map;

public class ModuleConfig {
    public String id;
    public String type;
    public Map<String, Object> params; // 这里的 params 依然保留 Map，因为每个模块的具体结构不同
}
