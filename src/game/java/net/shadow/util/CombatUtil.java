package net.shadow.util;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.shadow.core.ClientCore;

public final class CombatUtil {
    private CombatUtil() {}

    public static EntityLivingBase closestPlayer(Minecraft mc, double range) {
        if (mc.player == null || mc.world == null) return null;
        EntityLivingBase closest = null;
        double closestDistance = range;
        for (Entity entity : mc.world.loadedEntityList) {
            if (!(entity instanceof EntityPlayer) || entity == mc.player || entity.isDead) continue;
            EntityPlayer player = (EntityPlayer) entity;
            if (player.getHealth() <= 0.0F
                    || ClientCore.getInstance().getFriendManager().isFriend(player.getName())) continue;
            net.shadow.module.Module antiBot = ClientCore.getInstance().getModuleManager().getModule("AntiBot");
            if (antiBot instanceof net.shadow.module.impl.misc.AntiBot && antiBot.isEnabled()
                    && ((net.shadow.module.impl.misc.AntiBot) antiBot).isBot(player)) continue;
            double distance = mc.player.getDistanceToEntity(player);
            if (distance < closestDistance && mc.player.canEntityBeSeen(player)) {
                closest = player;
                closestDistance = distance;
            }
        }
        return closest;
    }

    public static float[] rotations(EntityPlayer player, EntityLivingBase target) {
        double dx = target.posX - player.posX;
        double dy = target.posY + target.getEyeHeight() - player.posY - player.getEyeHeight();
        double dz = target.posZ - player.posZ;
        double horizontal = MathHelper.sqrt(dx * dx + dz * dz);
        float yaw = (float) (MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
        float pitch = (float) -(MathHelper.atan2(dy, horizontal) * 180.0 / Math.PI);
        return new float[] { yaw, pitch };
    }
}
