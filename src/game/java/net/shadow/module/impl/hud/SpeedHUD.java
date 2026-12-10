package net.shadow.module.impl.hud;

import net.minecraft.client.Minecraft;

public class SpeedHUD extends HudModule {
    private String text(Minecraft mc) {
        double dx = mc.player.posX - mc.player.prevPosX;
        double dz = mc.player.posZ - mc.player.prevPosZ;
        return "Speed: " + Math.round(Math.sqrt(dx * dx + dz * dz) * 200) / 10.0 + " b/s";
    }

    public SpeedHUD() {
        super("SpeedHUD", "Movement speed", 2, 66);
    }

    @Override public int width(Minecraft mc) { return mc.fontRendererObj.getStringWidth(text(mc)); }
    @Override public int height(Minecraft mc) { return 9; }

    @Override public void draw(Minecraft mc, int x, int y) {
        mc.fontRendererObj.drawStringWithShadow(text(mc), x, y, 0xFFFFFF);
    }
}
