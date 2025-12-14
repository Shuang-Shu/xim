package module.grid;
import engine.BaseContext;
import engine.SimNode;
import engine.config.Configurable;
import engine.state.BufferedState;
import java.util.Map;

public class GridModule implements SimNode<BaseContext>, Configurable<BaseContext>, GridInterfaces.Writable {
    public static class GridData {
        public final int width, height;
        public final int[][] values;
        public GridData(int w, int h) {
            this.width = w; this.height = h;
            this.values = new int[w][h];
        }
    }
    private BufferedState<GridData> state;

    @Override
    public void configure(BaseContext ctx, Map<String, Object> params) {
        int w = (int) params.getOrDefault("width", 100);
        int h = (int) params.getOrDefault("height", 100);
        this.state = ctx.createState(new GridData(w, h));
        System.out.println("  [Grid] Init " + w + "x" + h);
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

    // Writable: 将修改动作推迟到 Commit 阶段
    @Override public void scheduleModification(int x, int y, int delta) {
        state.modify(data -> {
            if (x>=0 && x<data.width && y>=0 && y<data.height) {
                data.values[x][y] += delta;
                // Debug log to prove modification happened
                // System.out.println("    [Grid-Commit] Cell["+x+","+y+"] modified by " + delta);
            }
        });
    }

    @Override public void onTick(BaseContext ctx) {}
}
