package module.grid;
import engine.BaseContext;
import engine.SimNode;
import engine.config.Configurable;
import engine.state.BufferedState;

public class GridModule implements SimNode<BaseContext>, Configurable<BaseContext, GridModule.GridConfig>, GridInterfaces.Writable {
    
    // 1. 定义配置 POJO
    public static class GridConfig {
        public int width = 100; // 默认值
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
    private BufferedState<GridData> state;

    // 2. 指定配置类
    @Override
    public Class<GridConfig> getConfigClass() {
        return GridConfig.class;
    }

    // 3. 接收强类型的 Config 对象
    @Override
    public void configure(BaseContext ctx, GridConfig config) {
        this.state = ctx.createState(new GridData(config.width, config.height));
        System.out.println("  [Grid] Init " + config.width + "x" + config.height);
    }

    // Readable
    @Override public boolean isValid(int x, int y) {
        GridData d = state.get();
        return x >= 0 && x < d.width && y >= 0 && y < d.height;
    }
    @Override public int getValue(int x, int y) {
        if(!isValid(x, y)) return -1;
        return state.get().values[x][y];
    }

    // Writable
    @Override public void scheduleModification(int x, int y, int delta) {
        state.modify(data -> {
            if (x>=0 && x<data.width && y>=0 && y<data.height) {
                data.values[x][y] += delta;
            }
        });
    }

    @Override public void onTick(BaseContext ctx) {}
}
