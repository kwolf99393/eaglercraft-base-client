package net.shadow.module.impl.movement;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;

public class Step extends Module {
    private final NumberSetting height = new NumberSetting("Height", 1.0, 0.6, 2.0, 0.1);

    public Step() {
        super("Step", "Step up higher blocks", Category.MOVEMENT);
        addSetting(height);
    }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player != null) mc.player.stepHeight = height.getFloat();
        }, this);
    }

    @Override protected void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player != null) mc.player.stepHeight = 0.6F;
    }
}
