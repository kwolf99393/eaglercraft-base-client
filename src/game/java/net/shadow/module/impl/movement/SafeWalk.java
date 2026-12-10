package net.shadow.module.impl.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.util.math.AxisAlignedBB;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class SafeWalk extends Module {
    public SafeWalk() { super("SafeWalk", "Prevent walking off block edges", Category.MOVEMENT); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.world == null || !mc.player.onGround) return;
            double dx = mc.player.motionX * 1.5;
            double dz = mc.player.motionZ * 1.5;
            AxisAlignedBB below = mc.player.getEntityBoundingBox().offset(dx, -0.05, dz);
            if (mc.world.getCollisionBoxes(mc.player, below).isEmpty()) {
                mc.player.motionX *= 0.5;
                mc.player.motionZ *= 0.5;
            }
        }, this);
    }
}
