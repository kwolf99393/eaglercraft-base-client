package net.shadow.module.impl.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.shadow.core.ClientCore;
import net.shadow.event.events.Render2DEvent;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

import java.util.ArrayDeque;
import java.util.Deque;

public class Breadcrumbs extends Module {
    private final Deque<double[]> trail = new ArrayDeque<>();

    public Breadcrumbs() { super("Breadcrumbs", "Draw a short trail of recent positions", Category.RENDER); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null) return;
            if (trail.isEmpty() || distance(trail.peekLast(), mc.player.posX, mc.player.posZ) >= 0.35) {
                trail.addLast(new double[] { mc.player.posX, mc.player.posZ });
                while (trail.size() > 80) trail.removeFirst();
            }
        }, this);
        ClientCore.getInstance().getEventBus().register(Render2DEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || trail.size() < 2) return;
            int x = 8;
            int y = new ScaledResolution(mc).getScaledHeight() - 88;
            Gui.drawRect(x, y, x + 80, y + 80, 0x70000000);
            double scale = 2.0;
            for (double[] point : trail) {
                int px = x + 40 + (int) ((point[0] - mc.player.posX) * scale);
                int py = y + 40 + (int) ((point[1] - mc.player.posZ) * scale);
                if (px >= x && px < x + 80 && py >= y && py < y + 80) {
                    Gui.drawRect(px, py, px + 2, py + 2, 0xFF55FFFF);
                }
            }
        }, this);
    }

    private double distance(double[] point, double x, double z) {
        double dx = point[0] - x;
        double dz = point[1] - z;
        return Math.sqrt(dx * dx + dz * dz);
    }

    @Override protected void onDisable() { trail.clear(); }
}
