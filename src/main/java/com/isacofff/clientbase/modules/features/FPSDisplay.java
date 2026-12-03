package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

public class FPSDisplay extends Module {

    public Setting.NumberSetting posX = new Setting.NumberSetting("X", 2, 0, 1000, 1);
    public Setting.NumberSetting posY = new Setting.NumberSetting("Y", 2, 0, 1000, 1);

    public FPSDisplay() {
        super("FPS", Category.HUD);
        this.description = "Shows FPS on screen. Change X/Y in settings.";
        settings.add(posX);
        settings.add(posY);
    }

    public void render(FontRenderer fr) {
        if (!isEnabled()) return;
        int fps = Minecraft.getDebugFPS();
        String text = "FPS: " + fps;
        fr.drawStringWithShadow(text, (float) posX.getValue().intValue(), (float) posY.getValue().intValue(), 0xFFFFFF);
    }
}
