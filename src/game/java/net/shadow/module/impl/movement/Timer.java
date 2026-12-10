package net.shadow.module.impl.movement;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;

public class Timer extends Module {
    private final NumberSetting speed = new NumberSetting("Speed", 1.2, 0.5, 2.0, 0.1);

    public Timer() {
        super("Timer", "Adjust client tick speed", Category.MOVEMENT);
        addSetting(speed);
    }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc != null) mc.setClientTimerSpeed(speed.getFloat());
        }, this);
    }

    @Override protected void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null) mc.setClientTimerSpeed(1.0F);
    }
}
