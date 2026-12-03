package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.entity.EntityPlayerSP;

public class Coordinates extends Module {

    public Setting.NumberSetting posX = new Setting.NumberSetting("X", 2, 0, 1000, 1);
    public Setting.NumberSetting posY = new Setting.NumberSetting("Y", 14, 0, 1000, 1);

    public Coordinates() {
        super("Coordinates", Category.HUD);
        this.description = "Shows XYZ coordinates. Change X/Y in settings.";
        settings.add(posX);
        settings.add(posY);
    }

    public void render(FontRenderer fr) {
        if (!isEnabled()) return;
        EntityPlayerSP p = Minecraft.getMinecraft().player;
        if (p == null) return;
        String text = String.format("XYZ: %.1f / %.1f / %.1f", p.posX, p.posY, p.posZ);
        fr.drawStringWithShadow(text, (float) posX.getValue().intValue(), (float) posY.getValue().intValue(), 0xFFFFFF);
    }
}
