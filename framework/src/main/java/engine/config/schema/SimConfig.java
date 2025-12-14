package engine.config.schema;

import java.util.ArrayList;
import java.util.List;

public class SimConfig {
    public int ticks = 10; // 默认值
    public List<ModuleConfig> modules = new ArrayList<>();
    public List<PipelineConfig> pipeline = new ArrayList<>();
}
