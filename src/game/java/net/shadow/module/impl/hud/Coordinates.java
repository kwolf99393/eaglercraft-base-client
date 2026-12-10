package net.shadow.module.impl.hud;

import net.minecraft.client.Minecraft;

public class Coordinates extends HudModule {
    private String text(Minecraft mc) {
        return "XYZ " + Math.round(mc.player.posX * 10) / 10.0 + " " + Math.round(mc.player.posY * 10) / 10.0
                + " " + Math.round(mc.player.posZ * 10) / 10.0;
    }

    public Coordinates() {
        super("Coordinates", "XYZ coordinates", 2, 33);
        setEnabled(true);
    }

    @Override public int width(Minecraft mc) { return mc.fontRendererObj.getStringWidth(text(mc)); }
    @Override public int height(Minecraft mc) { return 9; }

    @Override public void draw(Minecraft mc, int x, int y) {
        mc.fontRendererObj.drawStringWithShadow(text(mc), x, y, 0xFFFFFF);
    }
}
