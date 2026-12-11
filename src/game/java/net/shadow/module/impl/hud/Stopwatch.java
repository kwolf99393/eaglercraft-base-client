package net.shadow.module.impl.hud;
import net.minecraft.client.Minecraft;
public class Stopwatch extends HudModule {
    private static long start, saved;
    public static void toggleRun() {
        if (start == 0) start = System.currentTimeMillis();
        else { saved += System.currentTimeMillis() - start; start = 0; }
    }
    public static boolean running() { return start != 0; }
    public static void reset() { start = 0; saved = 0; }
    public Stopwatch() { super("Stopwatch", "Start and stop timer", 2, 215); }
    static String time(long ms) {
        long s = ms / 1000;
        return String.valueOf(s / 60) + (s % 60 < 10 ? ":0" : ":") + (s % 60);
    }
    private String text() { return "Stopwatch " + time(saved + (start == 0 ? 0 : System.currentTimeMillis() - start)); }
    @Override public int width(Minecraft mc) { return mc.fontRendererObj.getStringWidth(text()); }
    @Override public int height(Minecraft mc) { return 9; }
    @Override public void draw(Minecraft mc, int x, int y) { mc.fontRendererObj.drawStringWithShadow(text(), x, y, 0xFFFFFF); }
}
