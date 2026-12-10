package net.shadow.module.impl.movement;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class BHop extends Module {
    public BHop() { super("BHop", "Automatically jump while moving", Category.MOVEMENT); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.player.movementInput == null || mc.currentScreen != null) return;
            if (mc.player.onGround && (mc.player.moveForward != 0.0F
                    || mc.player.moveStrafing != 0.0F)) mc.player.jump();
        }, this);
    }
}
