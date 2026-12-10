package net.shadow.module.impl.movement;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;

public class Speed extends Module {
    private final NumberSetting multiplier = new NumberSetting("Multiplier", 1.15, 1.0, 1.8, 0.05);

    public Speed() {
        super("Speed", "Increase movement speed", Category.MOVEMENT);
        addSetting(multiplier);
    }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.player.movementInput == null || mc.player.isInWater()
                    || mc.player.isElytraFlying()) return;
            float forward = mc.player.moveForward;
            float strafe = mc.player.moveStrafing;
            if (forward == 0.0F && strafe == 0.0F) return;
            double yaw = Math.toRadians(mc.player.rotationYaw);
            double scale = 0.02 * (multiplier.getValue() - 1.0);
            mc.player.motionX += (-Math.sin(yaw) * forward + Math.cos(yaw) * strafe) * scale;
            mc.player.motionZ += (Math.cos(yaw) * forward + Math.sin(yaw) * strafe) * scale;
        }, this);
    }
}
