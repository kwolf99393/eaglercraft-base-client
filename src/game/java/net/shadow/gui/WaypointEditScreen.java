package net.shadow.gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.shadow.module.impl.render.Waypoints;
import java.io.IOException;
public class WaypointEditScreen extends GuiScreen {
    private final Waypoints.Point point;
    private final boolean isNew;
    private GuiTextField name;
    private static final String[] COLOR_NAMES = {"Yellow", "Blue", "Purple", "Orange", "Red", "Teal"};
    public WaypointEditScreen(Waypoints.Point p) {
        isNew = p == null;
        point = isNew ? new Waypoints.Point() : p;
    }
    @Override public void initGui() {
        if (isNew) {
            point.x = (int) Math.floor(mc.player.posX); point.y = (int) Math.floor(mc.player.posY);
            point.z = (int) Math.floor(mc.player.posZ); point.dim = mc.player.dimension;
        }
        String old = name == null ? point.name : name.getText();
        name = new GuiTextField(9, fontRendererObj, width / 2 - 75, height / 2 - 40, 150, 20);
        name.setText(old);
        name.setFocused(true);
        buttonList.clear();
        buttonList.add(new GuiButton(0, width / 2 - 75, height / 2 - 14, 150, 20, "Color: " + COLOR_NAMES[point.color]));
        buttonList.add(new GuiButton(1, width / 2 - 75, height / 2 + 10, 150, 20, "Icon: " + Waypoints.ICONS[point.icon]));
        buttonList.add(new GuiButton(2, width / 2 - 75, height / 2 + 34, 150, 20, isNew ? "Create" : "Save"));
    }
    @Override protected void actionPerformed(GuiButton b) {
        if (b.id == 0) { point.color = indexOf(point.color); }
        if (b.id == 1) { point.icon = (point.icon + 1) % Waypoints.ICONS.length; }
        if (b.id == 2) {
            point.name = name.getText().trim().isEmpty() ? "Waypoint" : name.getText().trim();
            point.color = point.color % COLOR_NAMES.length;
            Waypoints.Point stored = point;
            if (isNew) Waypoints.all().add(stored);
            Waypoints.save();
            mc.displayGuiScreen(new WaypointListScreen());
            return;
        }
        initGui();
    }
    private int indexOf(int c) { return (c + 1) % COLOR_NAMES.length; }
    @Override protected void keyTyped(char c, int key) throws IOException {
        name.textboxKeyTyped(c, key);
        super.keyTyped(c, key);
    }
    @Override public void drawScreen(int mx, int my, float pt) {
        drawRect(width / 2 - 85, height / 2 - 60, width / 2 + 85, height / 2 + 60, 0xDD222222);
        drawCenteredString(fontRendererObj, isNew ? "Create Waypoint" : "Edit Waypoint", width / 2, height / 2 - 54, 0xFFFFFF);
        name.drawTextBox();
        Waypoints.icon(point.icon, width / 2 + 92, height / 2 - 14, 3, 0xFF000000 | Waypoints.COLORS[point.color]);
        super.drawScreen(mx, my, pt);
    }
}
