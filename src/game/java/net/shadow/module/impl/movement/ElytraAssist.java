package net.shadow.module.impl.movement;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class ElytraAssist extends Module {
    public ElytraAssist() { super("ElytraAssist", "Assist gliding with Elytra", Category.MOVEMENT); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || !mc.player.isElytraFlying() || mc.gameSettings == null) return;
            if (mc.gameSettings.keyBindJump.isKeyDown()) mc.player.motionY += 0.04;
            else if (mc.gameSettings.keyBindSneak.isKeyDown()) mc.player.motionY -= 0.04;
            if (mc.player.moveForward > 0.0F) {
                mc.player.motionX -= Math.sin(Math.toRadians(mc.player.rotationYaw)) * 0.015;
                mc.player.motionZ += Math.cos(Math.toRadians(mc.player.rotationYaw)) * 0.015;
            }
        }, this);
    }
}
