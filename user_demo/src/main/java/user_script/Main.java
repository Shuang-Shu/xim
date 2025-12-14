package user_script;

import engine.BaseContext;
import engine.config.ConfigLoader;
import engine.config.ModuleRegistry;
import module.grid.GridModule;
import module.grid.HasGrid;
import module.grid.GridInterfaces;
import module.ped.PedModule;
import module.ped.HasPed;
import module.smart.SmartModule;
import java.util.ArrayList;
import java.util.List;

public class Main {
    static class MyContext extends BaseContext implements HasGrid, HasPed {
        private GridModule grid;
        private final List<PedModule> peds = new ArrayList<>();

        public void setGrid(GridModule g) {
            this.grid = g;
        }

        public void addPed(PedModule p) {
            this.peds.add(p);
        }

        @Override
        public GridInterfaces.Writable grid() {
            return grid;
        }

        @Override
        public List<PedModule> peds() {
            return peds;
        }
    }

    public static void main(String[] args) {
        // Register Modules
        ModuleRegistry.register("Grid", GridModule::new);
        ModuleRegistry.register("Pedestrians", PedModule::new);
        ModuleRegistry.register("SmartAI", SmartModule::new);

        System.out.println("Current dir: " + System.getProperty("user.dir"));
        // Load & Run
        ConfigLoader.loadAndRun(
                "/home/shuangshu/study/code/project/xim_frm_demo/x-new/user_demo/config/sim_config.json",
                new MyContext());
    }
}
