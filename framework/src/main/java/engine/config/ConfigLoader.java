package engine.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import engine.BaseContext;
import engine.SimEngine;
import engine.SimNode;
import engine.chunk.AbstractChunkManager;
import engine.config.schema.ModuleConfig;
import engine.config.schema.PipelineConfig;
import engine.config.schema.SimConfig;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class ConfigLoader {

    public static void loadAndRun(String configFile, BaseContext ctx) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        // Jackson 默认支持 Case-Sensitive 的 Enum 映射，通常这就够了

        SimConfig config;
        try {
            config = mapper.readValue(new File(configFile), SimConfig.class);
        } catch (IOException e) {
            System.err.println("Error reading or parsing config file: " + configFile);
            throw new RuntimeException(e);
        }

        System.out.println(">>> Config Loaded: " + configFile + " (Ticks: " + config.ticks + ")");

        Map<String, Object> idToInstance = new HashMap<>();

        if (config.modules != null) {
            for (ModuleConfig modCfg : config.modules) {
                if (modCfg.id == null || modCfg.type == null) continue;

                Object instance = ModuleRegistry.create(modCfg.type);

                if (instance instanceof Configurable) {
                    @SuppressWarnings("unchecked")
                    Configurable<BaseContext, Object> configModule = (Configurable<BaseContext, Object>) instance;
                    Class<?> configClass = configModule.getConfigClass();
                    
                    Object configPOJO;
                    if (modCfg.params == null) {
                        try {
                            configPOJO = configClass.getDeclaredConstructor().newInstance();
                        } catch (Exception e) {
                            throw new RuntimeException("Default config init failed: " + modCfg.type, e);
                        }
                    } else {
                        configPOJO = mapper.convertValue(modCfg.params, configClass);
                    }
                    configModule.configure(ctx, configPOJO);
                } 
                else if (instance instanceof SimNode) {
                    @SuppressWarnings("unchecked")
                    SimNode<BaseContext> node = (SimNode<BaseContext>) instance;
                    node.onStart(ctx);
                }
                idToInstance.put(modCfg.id, instance);
            }
        }

        SimEngine<BaseContext> engine = new SimEngine<>(ctx);
        
        // 直接传递 Enum，不再需要字符串比较
        engine.setCommitPolicy(config.commitPolicy);

        Map<String, SimEngine<BaseContext>.TaskHandle> idToHandle = new HashMap<>();

        if (config.pipeline != null) {
            for (PipelineConfig stepCfg : config.pipeline) {
                if (stepCfg.run == null) continue;

                String id = stepCfg.run;
                Object instance = idToInstance.get(id);

                if (instance == null) {
                    System.err.println("Error: Pipeline ID not found: " + id);
                    continue;
                }

                SimEngine<BaseContext>.TaskHandle handle;
                
                if (instance instanceof AbstractChunkManager) {
                    @SuppressWarnings("unchecked")
                    AbstractChunkManager<?, ?> manager = (AbstractChunkManager<?, ?>) instance;
                    handle = (SimEngine<BaseContext>.TaskHandle) manager.addTo(engine);
                } else {
                    @SuppressWarnings("unchecked")
                    SimNode<BaseContext> node = (SimNode<BaseContext>) instance;
                    handle = engine.plan(node);
                }

                if (stepCfg.after != null && !stepCfg.after.isEmpty()) {
                    List<SimEngine<BaseContext>.TaskHandle> deps = new ArrayList<>();
                    for (String depId : stepCfg.after) {
                        SimEngine<BaseContext>.TaskHandle depHandle = idToHandle.get(depId);
                        if (depHandle != null) deps.add(depHandle);
                    }
                    if (!deps.isEmpty()) {
                        @SuppressWarnings("unchecked")
                        SimEngine<BaseContext>.TaskHandle[] depArray = deps.toArray(new SimEngine.TaskHandle[0]);
                        handle.after(depArray);
                    }
                }
                idToHandle.put(id, handle);
            }
        }

        engine.start(config.ticks);
    }
}
