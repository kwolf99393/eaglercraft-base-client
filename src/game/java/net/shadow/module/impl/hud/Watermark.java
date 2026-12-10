package net.shadow.module.impl.hud;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.module.settings.ColorSetting;

public class Watermark extends HudModule {
    private final ColorSetting color = new ColorSetting("Color", 0xFF55FFFF);

    public Watermark() {
        super("Watermark", "Client watermark", 2, 22);
        addSetting(color);
        setEnabled(true);
    }

    @Override public int width(Minecraft mc) { return mc.fontRendererObj.getStringWidth(ClientCore.NAME + " " + ClientCore.VERSION); }
    @Override public int height(Minecraft mc) { return 9; }

    @Override public void draw(Minecraft mc, int x, int y) {
        mc.fontRendererObj.drawStringWithShadow(ClientCore.NAME + " " + ClientCore.VERSION, x, y, color.getValue());
    }
}
