package net.shadow.module.impl.movement;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class AirJump extends Module {
    private boolean jumpConsumed;

    public AirJump() { super("AirJump", "Jump again while airborne", Category.MOVEMENT); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.gameSettings == null) return;
            boolean pressed = mc.gameSettings.keyBindJump.isKeyDown();
            if (!pressed) jumpConsumed = false;
            else if (!mc.player.onGround && !jumpConsumed) {
                mc.player.motionY = 0.42;
                jumpConsumed = true;
            }
        }, this);
    }

    @Override protected void onDisable() { jumpConsumed = false; }
}
