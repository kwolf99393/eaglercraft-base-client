package net.shadow.module.impl.combat;

import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;

public class Hitboxes extends Module {
    private final NumberSetting expansion = new NumberSetting("Expansion", 0.2, 0.0, 1.0, 0.05);

    public Hitboxes() {
        super("Hitboxes", "Expand player hitboxes", Category.COMBAT);
        addSetting(expansion);
    }

    public float getExpansion() { return 0.1F + expansion.getFloat(); }
}
