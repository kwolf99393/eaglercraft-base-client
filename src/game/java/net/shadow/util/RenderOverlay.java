package net.shadow.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.shadow.core.ClientCore;

public final class RenderOverlay {
    private RenderOverlay() {}

    public static void drawPlayerList(Minecraft mc, String heading, int color) {
        if (mc.player == null || mc.world == null || mc.fontRendererObj == null) return;
        ScaledResolution resolution = new ScaledResolution(mc);
        int y = 12;
        mc.fontRendererObj.drawStringWithShadow(heading, 6, y, 0xFFFFFFFF);
        y += 11;
        for (Entity entity : mc.world.loadedEntityList) {
            if (!(entity instanceof EntityPlayer) || entity == mc.player || entity.isDead) continue;
            EntityPlayer player = (EntityPlayer) entity;
            double distance = mc.player.getDistanceToEntity(player);
            if (distance > 128.0 || ClientCore.getInstance().getFriendManager().isFriend(player.getName())) continue;
            String text = player.getName() + " " + (int) distance + "m";
            mc.fontRendererObj.drawStringWithShadow(text, 6, y, color);
            y += 10;
        }
    }

    public static void drawTracerList(Minecraft mc) {
        if (mc.player == null || mc.world == null || mc.fontRendererObj == null) return;
        int y = 12;
        mc.fontRendererObj.drawStringWithShadow("Tracers", 6, y, 0xFFFFFFFF);
        y += 11;
        for (Entity entity : mc.world.loadedEntityList) {
            if (!(entity instanceof EntityPlayer) || entity == mc.player || entity.isDead) continue;
            EntityPlayer player = (EntityPlayer) entity;
            double dx = player.posX - mc.player.posX;
            double dz = player.posZ - mc.player.posZ;
            float targetYaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
            float difference = targetYaw - mc.player.rotationYaw;
            difference = ((difference + 540.0F) % 360.0F) - 180.0F;
            String direction = Math.abs(difference) < 35.0F ? "F"
                    : difference < 0.0F ? "L" : "R";
            mc.fontRendererObj.drawStringWithShadow(direction + " " + player.getName() + " "
                    + (int) mc.player.getDistanceToEntity(player) + "m", 6, y, 0xFFFFAA00);
            y += 10;
        }
    }

    public static void drawText(Minecraft mc, String text, int x, int y, int color) {
        if (mc.fontRendererObj != null) mc.fontRendererObj.drawStringWithShadow(text, x, y, color);
    }
}
