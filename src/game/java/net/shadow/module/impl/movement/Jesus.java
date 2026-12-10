package net.shadow.module.impl.movement;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class Jesus extends Module {
    public Jesus() { super("Jesus", "Keep afloat while in water", Category.MOVEMENT); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || !mc.player.isInWater() || mc.player.isSneaking()) return;
            if (mc.player.motionY < 0.0) mc.player.motionY = 0.0;
            if (mc.player.moveForward != 0.0F || mc.player.moveStrafing != 0.0F) {
                mc.player.motionY = Math.max(mc.player.motionY, 0.08);
            }
        }, this);
    }
}
