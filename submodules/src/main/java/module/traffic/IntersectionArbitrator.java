package module.traffic;

import engine.BaseContext;
import engine.SimNode;
import engine.config.Configurable;
import module.grid.GridModule;
import engine.framememory.FrameMemory;

import java.util.List;

public class IntersectionArbitrator implements SimNode<BaseContext>, Configurable<BaseContext, Object> {

    public static class CrossingIntent {
        public int agentId;
        public String type; 
        public CrossingIntent(int id, String t) { agentId=id; type=t; }
    }

    @Override
    public Class<Object> getConfigClass() { return Object.class; }

    @Override
    public void configure(BaseContext ctx, Object config) {}

    @Override
    public void onTick(BaseContext ctx) {
        if (!(ctx instanceof TrafficContext)) return;
        TrafficContext tCtx = (TrafficContext) ctx;

        List<CrossingIntent> intents = tCtx.getFrameMemory().readAll();
        if (intents.isEmpty()) return;

        boolean isGreen = tCtx.getTrafficLight().isGreen();
        System.out.println("  [Arbitrator] Processing " + intents.size() + " intents. Light: " + (isGreen ? "GRN" : "RED"));

        for (CrossingIntent intent : intents) {
            if ("CAR".equals(intent.type)) {
                if (isGreen) {
                    tCtx.getGrid().scheduleModification(50, 50, 10);
                    System.out.println("    -> Car " + intent.agentId + " PASSED.");
                } else {
                    System.out.println("    -> Car " + intent.agentId + " HALTED.");
                }
            } 
        }
    }
    
    public interface TrafficContext {
        FrameMemory<CrossingIntent> getFrameMemory();
        TrafficLightModule getTrafficLight();
        GridModule getGrid();
    }
}
