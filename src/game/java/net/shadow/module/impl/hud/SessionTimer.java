package net.shadow.module.impl.hud;
import net.minecraft.client.Minecraft;
public class SessionTimer extends HudModule {
    private static final long BEGAN = System.currentTimeMillis();
    public SessionTimer() { super("SessionTimer", "Time played", 2, 226); }
    private String text() { return "Session " + Stopwatch.time(System.currentTimeMillis() - BEGAN); }
    @Override public int width(Minecraft mc) { return mc.fontRendererObj.getStringWidth(text()); }
    @Override public int height(Minecraft mc) { return 9; }
    @Override public void draw(Minecraft mc, int x, int y) { mc.fontRendererObj.drawStringWithShadow(text(), x, y, 0xFFFFFF); }
}
