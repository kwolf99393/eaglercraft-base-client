package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.network.NetworkPlayerInfo;

public class PingDisplay extends Module {

    public Setting.NumberSetting posX = new Setting.NumberSetting("X", 2, 0, 1000, 1);
    public Setting.NumberSetting posY = new Setting.NumberSetting("Y", 38, 0, 1000, 1);

    public PingDisplay() {
        super("Ping", Category.HUD);
        this.description = "Shows your ping. Change X/Y in settings.";
        settings.add(posX);
        settings.add(posY);
    }

    public void render(FontRenderer fr) {
        if (!isEnabled()) return;
        Minecraft mc = Minecraft.getMinecraft();
        int ping = 0;
        if (mc.getConnection() != null && mc.player != null) {
            NetworkPlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUniqueID());
            if (info != null) ping = info.getResponseTime();
        }
        String text = "Ping: " + ping + "ms";
        fr.drawStringWithShadow(text, (float) posX.getValue().intValue(), (float) posY.getValue().intValue(), 0xFFFFFF);
    }
}
