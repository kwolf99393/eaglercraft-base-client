package net.shadow.module.impl.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;

public class Ping extends HudModule {
    private String text(Minecraft mc) {
        if (mc.getConnection() == null) return "Ping: -";
        NetworkPlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUniqueID());
        return info == null ? "Ping: -" : "Ping: " + info.getResponseTime() + "ms";
    }

    public Ping() {
        super("Ping", "Latency display", 2, 55);
    }

    @Override public int width(Minecraft mc) { return mc.fontRendererObj.getStringWidth(text(mc)); }
    @Override public int height(Minecraft mc) { return 9; }

    @Override public void draw(Minecraft mc, int x, int y) {
        mc.fontRendererObj.drawStringWithShadow(text(mc), x, y, 0xFFFFFF);
    }
}
