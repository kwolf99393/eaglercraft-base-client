package net.shadow.module.impl.movement;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class NoSlow extends Module {
    public NoSlow() { super("NoSlow", "Reduce item-use movement slowdown", Category.MOVEMENT); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.player.movementInput == null || !mc.player.isHandActive()) return;
            mc.player.moveForward *= 1.25F;
            mc.player.moveStrafing *= 1.25F;
        }, this);
    }
}
