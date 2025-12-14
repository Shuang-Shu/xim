package module.smart;

import engine.BaseContext;
import engine.SimNode;
import engine.config.Configurable;
import module.grid.HasGrid;
import module.ped.HasPed;
import java.util.Map;
import java.util.Random;

public class SmartModule<T extends HasGrid & HasPed> implements SimNode<T>, Configurable<BaseContext> {
    private final Random rand = new Random();

    @Override
    public void configure(BaseContext ctx, Map<String, Object> params) {
        int seed = (int) params.getOrDefault("seed", 0);
        rand.setSeed(seed);
    }

    @Override
    public void onTick(T ctx) {
        // AI 随机指挥行人移动
        ctx.peds().forEach(pedModule -> {
            pedModule.stream().forEach(agent -> {
                int r = rand.nextInt(10); // Reduce frequency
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
