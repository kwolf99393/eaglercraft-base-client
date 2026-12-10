package net.shadow.module.impl.combat;

import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;

public class Reach extends Module {
    private final NumberSetting extraRange = new NumberSetting("ExtraRange", 1.0, 0.0, 3.0, 0.1);

    public Reach() {
        super("Reach", "Increase client interaction range", Category.COMBAT);
        addSetting(extraRange);
    }

    public float getExtraRange() { return extraRange.getFloat(); }
    public float getEntityReach() { return 3.0F + extraRange.getFloat(); }
}
