package net.shadow.module.impl.hud;

import net.minecraft.client.Minecraft;

public class FPS extends HudModule {
    private String text(Minecraft mc) {
        return "FPS: " + Minecraft.getDebugFPS();
    }

    public FPS() {
        super("FPS", "FPS counter", 2, 44);
        setEnabled(true);
    }

    @Override public int width(Minecraft mc) { return mc.fontRendererObj.getStringWidth(text(mc)); }
    @Override public int height(Minecraft mc) { return 9; }

    @Override public void draw(Minecraft mc, int x, int y) {
        mc.fontRendererObj.drawStringWithShadow(text(mc), x, y, 0xFFFFFF);
    }
}
