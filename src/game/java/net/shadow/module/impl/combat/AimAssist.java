package net.shadow.module.impl.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;
import net.shadow.util.CombatUtil;

public class AimAssist extends Module {
    private final NumberSetting range = new NumberSetting("Range", 4.5, 1.0, 6.0, 0.1);
    private final NumberSetting strength = new NumberSetting("Strength", 0.25, 0.05, 1.0, 0.05);

    public AimAssist() {
        super("AimAssist", "Assists aiming at nearby players", Category.COMBAT);
        addSetting(range);
        addSetting(strength);
    }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.currentScreen != null) return;
            EntityLivingBase target = CombatUtil.closestPlayer(mc, range.getValue());
            if (target == null) return;
            float[] rotations = CombatUtil.rotations(mc.player, target);
            float factor = strength.getFloat();
            mc.player.rotationYaw += wrap(rotations[0] - mc.player.rotationYaw) * factor;
            mc.player.rotationPitch += (rotations[1] - mc.player.rotationPitch) * factor;
        }, this);
    }

    private float wrap(float angle) {
        angle %= 360.0F;
        if (angle >= 180.0F) angle -= 360.0F;
        if (angle < -180.0F) angle += 360.0F;
        return angle;
    }
}
