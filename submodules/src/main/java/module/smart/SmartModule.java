package module.smart;

import engine.BaseContext;
import engine.SimNode;
import engine.config.Configurable;
import module.grid.HasGrid;
import module.ped.HasPed;
import java.util.Random;

public class SmartModule<T extends HasGrid & HasPed>
        implements SimNode<T>, Configurable<BaseContext, SmartModule.SmartConfig> {

    // 1. 定义配置 POJO
    public static class SmartConfig {
        public int seed = 0;
    }

    private final Random rand = new Random();

    @Override
    public Class<SmartConfig> getConfigClass() {
        return SmartConfig.class;
    }

    @Override
    public void configure(BaseContext ctx, SmartConfig config) {
        rand.setSeed(config.seed);
        System.out.println("  [SmartAI] Seed set to " + config.seed);
    }

    @Override
    public void onTick(T ctx) {
        ctx.peds().forEach(pedModule -> {
            pedModule.stream().forEach(agent -> {
                int r = rand.nextInt(10);
                int dx = 0, dy = 0;
                if (r == 1)
                    dx = 1;
                else if (r == 2)
                    dx = -1;
                if (dx != 0 || dy != 0)
                    pedModule.moveAgent(ctx, agent.id, dx, dy);
            });
        });
    }
}
