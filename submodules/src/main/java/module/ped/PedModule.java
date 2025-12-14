package module.ped;

import engine.BaseContext;
import engine.chunk.AbstractChunkManager;
import engine.config.Configurable;
import module.grid.HasGrid;
import java.util.concurrent.atomic.AtomicInteger;

public class PedModule extends AbstractChunkManager<Agent, HasGrid>
        implements Configurable<BaseContext, PedModule.PedConfig> {

    // 1. 定义配置 POJO
    public static class PedConfig {
        public int count = 50;
    }

    private final AtomicInteger idCounter = new AtomicInteger(0);

    public PedModule() {
        super(50);
    }

    // 2. 指定配置类
    @Override
    public Class<PedConfig> getConfigClass() {
        return PedConfig.class;
    }

    // 3. 接收 Config 对象
    @Override
    public void configure(BaseContext ctx, PedConfig config) {
        this.init(ctx, config.count);
        System.out.println("  [Ped] Spawning " + config.count);
        for (int i = 0; i < config.count; i++)
            this.spawn(i % 50, i % 50);
    }

    @Override
    protected PedChunk createChunk(int id) {
        return new PedChunk(id);
    }

    public void spawn(int x, int y) {
        int id = idCounter.getAndIncrement();
        int chunkIdx = id / chunkSize;
        if (chunkIdx < chunks.size())
            chunks.get(chunkIdx).addDirectly(new Agent(id, x, y));
    }

    public void moveAgent(HasGrid ctx, int globalId, int dx, int dy) {
        sendCommand(globalId, agent -> {
            int nx = agent.x + dx;
            int ny = agent.y + dy;
            if (ctx.grid().isValid(nx, ny)) {
                agent.x = nx;
                agent.y = ny;
                ctx.grid().scheduleModification(nx, ny, 1);
            }
        });
    }
}
