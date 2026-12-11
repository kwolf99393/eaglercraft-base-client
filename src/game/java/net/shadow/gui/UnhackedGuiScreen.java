package net.shadow.gui;
import net.minecraft.client.gui.GuiScreen;
import net.shadow.core.ClientCore;
import net.shadow.module.Module;
import net.shadow.module.impl.hud.HudModule;
import net.shadow.module.impl.hud.Stopwatch;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
public class UnhackedGuiScreen extends GuiScreen {
    private static final String[] TITLES = {"HUD", "Visual", "Chat", "Tools"};
    private List<String> rows(int col) {
        List<String> out = new ArrayList<>();
        if (col == 0) {
            for (Module m : ClientCore.getInstance().getModuleManager().getModules())
                if (m instanceof HudModule && !m.getName().equals("Radar") && !m.getName().equals("Notifications")) out.add(m.getName());
        }
        if (col == 1) { out.add("Waypoints"); out.add("NoWeather"); out.add("NoHurtCam"); }
        if (col == 2) { out.add("AutoGG"); out.add("ChatFilter"); }
        if (col == 3) { out.add("Edit HUD"); out.add("Waypoint list"); out.add(Stopwatch.running() ? "Stop watch" : "Start watch"); out.add("Reset watch"); }
        return out;
    }
    private int panel() { return Math.min(100, (width - 20) / 4); }
    @Override public void drawScreen(int mx, int my, float pt) {
        drawRect(0, 0, width, height, 0x88000000);
        for (int col = 0; col < 4; col++) {
            int x = 10 + col * panel(), y = 20;
            drawRect(x, y, x + panel() - 4, y + 12, 0xDD111111);
            drawString(fontRendererObj, TITLES[col], x + 4, y + 2, 0x55FFFF);
            for (String name : rows(col)) {
                y += 12;
                Module m = ClientCore.getInstance().getModuleManager().getModule(name);
                drawRect(x, y, x + panel() - 4, y + 12, m != null && m.isEnabled() ? 0xAA1155AA : 0x99222222);
                drawString(fontRendererObj, fontRendererObj.trimStringToWidth(name, panel() - 8), x + 4, y + 2, 0xFFFFFF);
            }
        }
        super.drawScreen(mx, my, pt);
    }
    @Override protected void mouseClicked(int mx, int my, int button) throws IOException {
        int col = (mx - 10) / panel(), row = (my - 32) / 12;
        if (mx < 10 || my < 32 || col > 3 || row >= rows(col).size()) return;
        String name = rows(col).get(row);
        if (name.equals("Edit HUD")) mc.displayGuiScreen(new HudEditorScreen());
        else if (name.equals("Waypoint list")) mc.displayGuiScreen(new WaypointListScreen());
        else if (name.endsWith(" watch") && name.startsWith("Reset")) Stopwatch.reset();
        else if (name.endsWith(" watch")) Stopwatch.toggleRun();
        else {
            Module m = ClientCore.getInstance().getModuleManager().getModule(name);
            if (m != null) m.setEnabled(!m.isEnabled());
            ClientCore.getInstance().getConfigManager().save();
        }
    }
    @Override public boolean doesGuiPauseGame() { return false; }
}
