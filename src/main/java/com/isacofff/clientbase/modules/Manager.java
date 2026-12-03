package com.isacofff.clientbase.modules;

import com.isacofff.clientbase.modules.features.*;
import com.isacofff.clientbase.Category;
import net.minecraft.client.gui.FontRenderer;

import java.util.ArrayList;

public class Manager {

    public final ArrayList<Module> modules = new ArrayList<>();

    public void init() {
        modules.add(new ClickGui());

        // Movement
        modules.add(new AutoSprint());

        // Render
        modules.add(new FullBright());
        modules.add(new NoFog());
        modules.add(new LowFire());

        // HUD
        modules.add(new FPSDisplay());
        modules.add(new Coordinates());
        modules.add(new CPSDisplay());
        modules.add(new PingDisplay());
        modules.add(new ArmorHUD());
        modules.add(new PotionStatus());

        modules.add(new ExampleModule());
    }

    public void onTick() {
        for (Module m : modules) {
            if (m.isEnabled()) {
                m.onUpdate();
            }
        }
    }

    /** Called every frame from GuiIngame to draw HUD modules */
    public void renderHud(FontRenderer fr) {
        for (Module m : modules) {
            if (!m.isEnabled()) continue;
            if (m instanceof FPSDisplay) ((FPSDisplay) m).render(fr);
            else if (m instanceof Coordinates) ((Coordinates) m).render(fr);
            else if (m instanceof CPSDisplay) ((CPSDisplay) m).render(fr);
            else if (m instanceof PingDisplay) ((PingDisplay) m).render(fr);
        }
    }

    public ArrayList<Module> getModules() {
        return modules;
    }

    public <T extends Module> T getModule(Class<T> classs) {
        for (Module m : modules) {
            if (classs.isInstance(m)) return classs.cast(m);
        }
        return null;
    }

    public Module getModuleByName(String name) {
        for (Module m : modules) {
            if (m.getName().equalsIgnoreCase(name)) return m;
        }
        return null;
    }

    public ArrayList<Module> getModulesByCategory(Category c) {
        ArrayList<Module> list = new ArrayList<>();
        for (Module m : modules) {
            if (m.getCategory() == c) list.add(m);
        }
        return list;
    }
}
