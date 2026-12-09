package net.shadow.module.impl.player;

import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;

/**
 * FastPlace: rightClickDelayTimer is private on this Eagler Minecraft build.
 * Stub that keeps the module visible; full effect needs a small vanilla hook.
 */
public class FastPlace extends Module {
    private final NumberSetting delay = new NumberSetting("Delay", 0.0, 0.0, 4.0, 1.0);

    public FastPlace() {
        super("FastPlace", "Faster block placing (needs MC hook)", Category.PLAYER);
        addSetting(delay);
    }

    public int getDelay() {
        return delay.getInt();
    }
}
