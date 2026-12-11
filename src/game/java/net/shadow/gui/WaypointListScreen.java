package net.shadow.gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.shadow.module.impl.render.Waypoints;
public class WaypointListScreen extends GuiScreen {
    private static final String[] ACTIONS = {"Teleport", "On", "Delete", "Edit", "Chat"};
    private int page;
    private int rows() { return Math.max(1, (height - 76) / 22); }
    @Override public void initGui() {
        buttonList.clear();
        for (int i = page * rows(); i < Waypoints.all().size() && i < (page + 1) * rows(); i++) {
            int y = 40 + (i - page * rows()) * 22;
            for (int a = 0; a < 5; a++) {
                String label = a == 1 && !Waypoints.all().get(i).on ? "Off" : ACTIONS[a];
                buttonList.add(new GuiButton(100 + i * 5 + a, width - 262 + a * 52, y, 50, 20, label));
            }
        }
        buttonList.add(new GuiButton(0, width / 2 - 154, height - 28, 100, 20, "New..."));
        buttonList.add(new GuiButton(1, width / 2 - 50, height - 28, 100, 20, "Next page"));
        buttonList.add(new GuiButton(2, width / 2 + 54, height - 28, 100, 20, "Close"));
    }
    @Override protected void actionPerformed(GuiButton b) {
        if (b.id == 0) mc.displayGuiScreen(new WaypointEditScreen(null));
        else if (b.id == 1) { page = (page + 1) * rows() < Waypoints.all().size() ? page + 1 : 0; initGui(); }
        else if (b.id == 2) mc.displayGuiScreen(null);
        else {
            Waypoints.Point p = Waypoints.all().get((b.id - 100) / 5);
            int a = (b.id - 100) % 5;
            if (a == 0) { mc.player.sendChatMessage("/tp " + p.x + " " + p.y + " " + p.z); mc.displayGuiScreen(null); }
            if (a == 1) p.on = !p.on;
            if (a == 2) Waypoints.all().remove(p);
            if (a == 3) mc.displayGuiScreen(new WaypointEditScreen(p));
            if (a == 4) { mc.player.sendChatMessage(p.name + ": " + p.x + " " + p.y + " " + p.z); mc.displayGuiScreen(null); }
            if (a == 1 || a == 2) { Waypoints.save(); initGui(); }
        }
    }
    @Override public void drawScreen(int mx, int my, float pt) {
        drawRect(0, 0, width, height, 0xAA000000);
        drawCenteredString(fontRendererObj, "Manage waypoints", width / 2, 10, 0x55FFFF);
        drawString(fontRendererObj, "Distance", 8, 28, 0xFFFFFF);
        drawString(fontRendererObj, "Name", 70, 28, 0xFFFFFF);
        for (int i = page * rows(); i < Waypoints.all().size() && i < (page + 1) * rows(); i++) {
            Waypoints.Point p = Waypoints.all().get(i);
            int y = 46 + (i - page * rows()) * 22;
            Waypoints.icon(p.icon, 8, y, 1, 0xFF000000 | Waypoints.COLORS[p.color]);
            drawString(fontRendererObj, (int) mc.player.getDistance(p.x, p.y, p.z) + "m", 20, y, Waypoints.COLORS[p.color]);
            drawString(fontRendererObj, fontRendererObj.trimStringToWidth(p.name, Math.max(20, width - 336)), 70, y, Waypoints.COLORS[p.color]);
        }
        super.drawScreen(mx, my, pt);
    }
}
