package engine.config.schema;

import java.util.ArrayList;
import java.util.List;

public class PipelineConfig {
    public String run;
    public List<String> after = new ArrayList<>();
}
