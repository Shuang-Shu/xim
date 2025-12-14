package engine.config.schema;

import engine.CommitPolicy;
import java.util.ArrayList;
import java.util.List;

public class SimConfig {
    public int ticks = 10;

    // Jackson 会自动将 JSON 字符串 "PARALLEL" 映射为 Enum.PARALLEL
    public CommitPolicy commitPolicy = CommitPolicy.SERIAL;

    public List<ModuleConfig> modules = new ArrayList<>();
    public List<PipelineConfig> pipeline = new ArrayList<>();
}
