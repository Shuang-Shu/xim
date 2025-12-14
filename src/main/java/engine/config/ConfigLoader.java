package engine.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import engine.BaseContext;
import engine.SimEngine;
import engine.SimNode;
import engine.chunk.AbstractChunkManager;
import module.grid.GridModule;
import module.ped.PedModule;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class ConfigLoader {
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static void loadAndRun(String configFile, BaseContext ctx) {
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> config;

        try {
            // Read and parse the JSON file
            config = mapper.readValue(new File(configFile), new TypeReference<Map<String, Object>>() {
            });
        } catch (IOException e) {
            System.err.println("Error reading or parsing config file: " + configFile);
            throw new RuntimeException(e);
        }

        System.out.println(">>> Config Loaded: " + configFile);

        Map<String, Object> idToInstance = new HashMap<>();

        // Modules Configuration
        List<Map<String, Object>> modulesCfg = (List<Map<String, Object>>) config.get("modules");
        if (modulesCfg != null) {
            for (var modCfg : modulesCfg) {
                String id = (String) modCfg.get("id");
                String type = (String) modCfg.get("type");
                Map<String, Object> params = (Map<String, Object>) modCfg.get("params");
                Object instance = ModuleRegistry.create(type);

                // 简单的依赖注入 Hack (unchanged logic)
                try {
                    if (instance instanceof GridModule)
                        ctx.getClass().getMethod("setGrid", GridModule.class).invoke(ctx, instance);
                    else if (instance instanceof PedModule)
                        ctx.getClass().getMethod("addPed", PedModule.class).invoke(ctx, instance);
                } catch (Exception e) {
                    // Ignore reflection errors for simplicity, as in the original code
                }

                if (instance instanceof Configurable)
                    ((Configurable) instance).configure(ctx, params != null ? params : Collections.emptyMap());
                else if (instance instanceof SimNode)
                    ((SimNode) instance).onStart(ctx);

                idToInstance.put(id, instance);
            }
        }

        // Pipeline Configuration
        SimEngine engine = new SimEngine(ctx);
        List<Map<String, Object>> pipelineCfg = (List<Map<String, Object>>) config.get("pipeline");
        Map<String, SimEngine.TaskHandle> idToHandle = new HashMap<>();

        if (pipelineCfg != null) {
            for (var stepCfg : pipelineCfg) {
                String id = (String) stepCfg.get("run");
                List<String> afterIds = (List<String>) stepCfg.get("after");
                Object instance = idToInstance.get(id);

                if (instance == null) {
                    System.err.println("Error: Pipeline step ID not found in modules: " + id);
                    continue;
                }

                SimEngine.TaskHandle handle;
                if (instance instanceof AbstractChunkManager)
                    handle = ((AbstractChunkManager) instance).addTo(engine);
                else
                    handle = engine.plan((SimNode) instance);

                if (afterIds != null && !afterIds.isEmpty()) {
                    List<SimEngine.TaskHandle> deps = new ArrayList<>();
                    for (String s : afterIds) {
                        SimEngine.TaskHandle depHandle = idToHandle.get(s);
                        if (depHandle != null) {
                            deps.add(depHandle);
                        } else {
                            System.err.println("Warning: Dependency ID not found for task " + id + ": " + s);
                        }
                    }
                    handle.after(deps.toArray(new SimEngine.TaskHandle[0]));
                }
                idToHandle.put(id, handle);
            }
        }

        // Start Engine
        int ticks = (int) (config.get("ticks") instanceof Integer ? config.get("ticks") : 10);
        engine.start(ticks);
    }
}
