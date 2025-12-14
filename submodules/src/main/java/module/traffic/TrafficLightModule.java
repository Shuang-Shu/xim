package module.traffic;

import engine.BaseContext;
import engine.SimNode;
import engine.config.Configurable;
import engine.state.AtomicState;

public class TrafficLightModule implements SimNode<BaseContext>, Configurable<BaseContext, TrafficLightModule.Config> {

    public static class Config {
        public boolean isGreen = true;
    }

    public static class LightData {
        public boolean isGreen;
        public LightData(boolean g) { isGreen = g; }
    }

    private AtomicState<LightData> state;

    @Override
    public Class<Config> getConfigClass() { return Config.class; }

    @Override
    public void configure(BaseContext ctx, Config config) {
        this.state = ctx.createState(new LightData(config.isGreen));
    }
    
    public boolean isGreen() { return state.get().isGreen; }
    
    public void setGreen(boolean val) {
        state.update(d -> { d.isGreen = val; return d; });
    }

    @Override
    public void onTick(BaseContext ctx) {}
}
