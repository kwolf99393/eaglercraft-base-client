package net.shadow.module.impl.render;

import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;

public class Zoom extends Module {
    private final NumberSetting factor = new NumberSetting("Factor", 4.0, 1.5, 8.0, 0.5);

    public Zoom() {
        super("Zoom", "Zoom the camera field of view", Category.RENDER);
        addSetting(factor);
    }

    public float getFactor() { return factor.getFloat(); }
}
