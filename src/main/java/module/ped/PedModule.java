package module.ped;

import engine.BaseContext;
import engine.chunk.AbstractChunkManager;
import module.grid.HasGrid;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class PedModule extends AbstractChunkManager<Agent, HasGrid> {
    private final AtomicInteger idCounter = new AtomicInteger(0);

    public PedModule() {
        super(50);
    } // Small chunk size for demo

    @Override
    public void configure(BaseContext ctx, Map<String, Object> params) {
        int count = (int) params.getOrDefault("count", 50);
        this.init(ctx, count);
        System.out.println("  [Ped] Spawning " + count);
        for (int i = 0; i < count; i++)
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

            // 1. Read Grid (Safe)
            if (ctx.grid().isValid(nx, ny)) {
                agent.x = nx;
                agent.y = ny;

                // 2. Modify Grid (Safe via Schedule)
                // 模拟踩踏：让地面数值+1
                ctx.grid().scheduleModification(nx, ny, 1);
            }
        });
    }
}
