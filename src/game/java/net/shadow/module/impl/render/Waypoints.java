package net.shadow.module.impl.render;
import net.lax1dude.eaglercraft.internal.vfs2.VFile2;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.shadow.core.ClientCore;
import net.shadow.event.events.Render2DEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import java.util.ArrayList;
import java.util.List;
public class Waypoints extends Module {
    public static class Point {
        public String name = "Waypoint";
        public int x, y, z, dim, color, icon;
        public boolean on = true;
    }
    public static final int[] COLORS = {0xFFFF33, 0x33DDFF, 0xDD33FF, 0xFFAA22, 0xFF3344, 0x33FFCC};
    public static final String[] ICONS = {"Heart", "Sword", "Anchor", "Diamond", "House", "Ring"};
    private static final String[][] ART = {
        {"0110110", "1111111", "1111111", "0111110", "0011100", "0001000", "0000000"},
        {"1100000", "1110000", "0111000", "0011101", "0001110", "0000110", "0001011"},
        {"0011100", "0010100", "0001000", "1001001", "1001001", "0111110", "0001000"},
        {"0001000", "0011100", "0111110", "1111111", "0111110", "0011100", "0001000"},
        {"0001000", "0011100", "0111110", "1111111", "0110110", "0110110", "0110110"},
        {"0011100", "0110110", "1100011", "1100011", "1100011", "0110110", "0011100"}};
    private static List<Point> points;
    private static final String FILE = "shadow/waypoints.txt";

    public static List<Point> all() {
        if (points != null) return points;
        points = new ArrayList<>();
        try {
            VFile2 f = new VFile2(FILE);
            if (!f.exists()) return points;
            for (String line : f.getAllChars().split("\n")) {
                String[] a = line.split("\t");
                if (a.length < 8) continue;
                Point p = new Point();
                p.x = Integer.parseInt(a[0]); p.y = Integer.parseInt(a[1]); p.z = Integer.parseInt(a[2]);
                p.dim = Integer.parseInt(a[3]); p.color = Integer.parseInt(a[4]); p.icon = Integer.parseInt(a[5]);
                p.on = Boolean.parseBoolean(a[6]); p.name = a[7];
                points.add(p);
            }
        } catch (Throwable ignored) {
        }
        return points;
    }

    public static void save() {
        StringBuilder s = new StringBuilder();
        for (Point p : all()) s.append(p.x).append('\t').append(p.y).append('\t').append(p.z).append('\t').append(p.dim)
                .append('\t').append(p.color).append('\t').append(p.icon).append('\t').append(p.on).append('\t').append(p.name).append('\n');
        try { new VFile2(FILE).setAllChars(s.toString()); } catch (Throwable ignored) { }
    }

    public static void icon(int icon, int x, int y, int size, int argb) {
        for (int r = 0; r < 7; r++)
            for (int c = 0; c < 7; c++)
                if (ART[icon][r].charAt(c) == '1') Gui.drawRect(x + c * size, y + r * size, x + (c + 1) * size, y + (r + 1) * size, argb);
    }

    public Waypoints() { super("Waypoints", "Saved locations", Category.RENDER); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(Render2DEvent.class, e -> render(), this);
    }

    private void render() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null || ClientCore.getInstance().isPanic()) return;
        mc.entityRenderer.setupOverlayRendering();
        ScaledResolution sr = new ScaledResolution(mc);
        int w = sr.getScaledWidth(), h = sr.getScaledHeight();
        double yaw = Math.toRadians(mc.player.rotationYaw), pitch = Math.toRadians(mc.player.rotationPitch);
        double sy = Math.sin(yaw), cy = Math.cos(yaw), sp = Math.sin(pitch), cp = Math.cos(pitch);
        double focal = (h / 2.0) / Math.tan(Math.toRadians(mc.gameSettings.fovSetting) / 2.0);
        for (Point p : all()) {
            if (!p.on || p.dim != mc.player.dimension) continue;
            double dx = p.x + 0.5 - mc.player.posX, dz = p.z + 0.5 - mc.player.posZ;
            double dy = p.y + 1 - (mc.player.posY + mc.player.getEyeHeight());
            double depth = -dx * sy * cp - dy * sp + dz * cy * cp;
            if (depth < 0.5) continue;
            double right = -dx * cy - dz * sy;
            double up = -dx * sy * sp + dy * cp + dz * cy * sp;
            int px = (int) (w / 2 + right / depth * focal), py = (int) (h / 2 - up / depth * focal);
            if (px < -20 || px > w + 20) continue;
            int rgb = COLORS[p.color];
            Gui.drawRect(px - 4, 0, px + 4, Math.max(0, py - 9), 0x33000000 | rgb);
            Gui.drawRect(px - 1, 0, px + 1, Math.max(0, py - 9), 0x77000000 | rgb);
            icon(p.icon, px - 7, py - 7, 2, 0xFF000000 | rgb);
            String label = p.name + " " + (int) Math.sqrt(dx * dx + dy * dy + dz * dz) + "m";
            mc.fontRendererObj.drawStringWithShadow(label, px - mc.fontRendererObj.getStringWidth(label) / 2, py + 10, rgb);
        }
    }
}
