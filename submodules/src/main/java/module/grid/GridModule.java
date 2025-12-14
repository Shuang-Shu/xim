package module.grid;
import engine.BaseContext;
import engine.SimNode;
import engine.config.Configurable;
import engine.state.AtomicState;

public class GridModule implements SimNode<BaseContext>, Configurable<BaseContext, GridModule.GridConfig>, GridInterfaces.Writable {
    
    public static class GridConfig {
        public int width = 100;
        public int height = 100;
    }

    public static class GridData {
        public final int width, height;
        public final int[][] values;
        public GridData(int w, int h) {
            this.width = w; this.height = h;
            this.values = new int[w][h];
        }
    }
    private AtomicState<GridData> state;

    @Override
    public Class<GridConfig> getConfigClass() {
        return GridConfig.class;
    }

    @Override
    public void configure(BaseContext ctx, GridConfig config) {
        this.state = ctx.createState(new GridData(config.width, config.height));
        System.out.println("  [Grid] Init " + config.width + "x" + config.height);
    }

    @Override public boolean isValid(int x, int y) {
        GridData d = state.get();
        return x >= 0 && x < d.width && y >= 0 && y < d.height;
    }
    @Override public int getValue(int x, int y) {
        if(!isValid(x, y)) return -1;
        return state.get().values[x][y];
    }

    @Override public void scheduleModification(int x, int y, int delta) {
        // === 修复点 ===
        // 同样，update 需要返回 data 对象
        state.update(data -> {
            if (x >= 0 && x < data.width && y >= 0 && y < data.height) {
                data.values[x][y] += delta;
            }
            return data;
        });
    }

    @Override public void onTick(BaseContext ctx) {}
}
