package user_script;

import engine.BaseContext;
import engine.config.ConfigLoader;
import engine.config.ModuleRegistry;
import module.grid.GridModule;
import module.grid.HasGrid;
import module.grid.GridInterfaces;
import engine.framememory.FrameMemory; // Correct Import
import module.traffic.IntersectionArbitrator;
import module.traffic.TrafficLightModule;

public class Main {

    static class MyTrafficContext extends BaseContext implements HasGrid, IntersectionArbitrator.TrafficContext {
        public GridModule grid;
        public TrafficLightModule trafficLight;
        public FrameMemory<IntersectionArbitrator.CrossingIntent> frameMemory; 
        public IntersectionArbitrator arbitrator;

        public void setGrid(GridModule g) { this.grid = g; }
        public void setTrafficLight(TrafficLightModule t) { this.trafficLight = t; }
        public void setFrameMemory(FrameMemory<IntersectionArbitrator.CrossingIntent> fm) { this.frameMemory = fm; }
        public void setArbitrator(IntersectionArbitrator a) { this.arbitrator = a; }

        @Override public GridInterfaces.Writable grid() { return grid; }
        @Override public FrameMemory<IntersectionArbitrator.CrossingIntent> getFrameMemory() { return frameMemory; }
        @Override public TrafficLightModule getTrafficLight() { return trafficLight; }
        @Override public GridModule getGrid() { return grid; }
    }
    
    public static class CarProducer implements engine.SimNode<MyTrafficContext>, engine.config.Configurable<BaseContext, Object> {
        @Override public Class<Object> getConfigClass() { return Object.class; }
        @Override public void configure(BaseContext ctx, Object c) {}
        
        @Override
        public void onTick(MyTrafficContext ctx) {
            ctx.frameMemory.post(new IntersectionArbitrator.CrossingIntent(1, "CAR"));
        }
    }

    public static void main(String[] args) {
        ModuleRegistry.register("Grid", GridModule::new);
        ModuleRegistry.register("TrafficLight", TrafficLightModule::new);
        ModuleRegistry.register("FrameMemory", FrameMemory::new); 
        ModuleRegistry.register("Arbitrator", IntersectionArbitrator::new);
        ModuleRegistry.register("CarProducer", CarProducer::new);

        System.out.println("Current dir: " + System.getProperty("user.dir"));
        
        String configFile = "user_demo/config/auto_reset_demo.json";
        generateConfig(configFile);

        ConfigLoader.loadAndRun(configFile, new MyTrafficContext());
    }
    
    private static void generateConfig(String path) {
        try (java.io.PrintWriter out = new java.io.PrintWriter(path)) {
            out.println("{");
            out.println("  \"ticks\": 5,");
            out.println("  \"commitPolicy\": \"SERIAL\",");
            out.println("  \"modules\": [");
            out.println("    { \"id\": \"grid\", \"type\": \"Grid\", \"params\": { \"width\": 10, \"height\": 10 } },");
            out.println("    { \"id\": \"light\", \"type\": \"TrafficLight\", \"params\": { \"isGreen\": false } },");
            
            // 依然需要定义，因为需要注入到 Context
            out.println("    { \"id\": \"mem\", \"type\": \"FrameMemory\" },");
            
            out.println("    { \"id\": \"arb\", \"type\": \"Arbitrator\" },");
            out.println("    { \"id\": \"cars\", \"type\": \"CarProducer\" }");
            out.println("  ],");
            out.println("  \"pipeline\": [");
            out.println("    { \"run\": \"grid\" },");
            out.println("    { \"run\": \"light\" },");
            out.println("    { \"run\": \"cars\" },");
            // 注意：这里不再需要配置 mem 的运行，因为它已经不是 SimNode 了
            // 它在 System Phase 自动重置
            out.println("    { \"run\": \"arb\", \"after\": [\"cars\", \"light\"] }");
            out.println("  ]");
            out.println("}");
        } catch (Exception e) { e.printStackTrace(); }
    }
}
