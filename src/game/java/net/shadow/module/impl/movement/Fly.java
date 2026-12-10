package net.shadow.module.impl.movement;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;

public class Fly extends Module {
    private final NumberSetting speed = new NumberSetting("Speed", 0.4, 0.1, 2.0, 0.1);
    private boolean previousAllowFlying;
    private boolean previousFlying;

    public Fly() {
        super("Fly", "Creative-like flight", Category.MOVEMENT);
        addSetting(speed);
    }

    @Override protected void onEnable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player != null) {
            previousAllowFlying = mc.player.capabilities.allowFlying;
            previousFlying = mc.player.capabilities.isFlying;
            mc.player.capabilities.allowFlying = true;
            mc.player.capabilities.isFlying = true;
        }
    }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.gameSettings == null) return;
            mc.player.capabilities.allowFlying = true;
            mc.player.capabilities.isFlying = true;
            mc.player.motionY = mc.gameSettings.keyBindJump.isKeyDown() ? speed.getValue()
                    : mc.gameSettings.keyBindSneak.isKeyDown() ? -speed.getValue() : 0.0;
        }, this);
    }

    @Override protected void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player != null) {
            mc.player.capabilities.allowFlying = previousAllowFlying;
            mc.player.capabilities.isFlying = previousFlying && previousAllowFlying;
        }
    }
}
