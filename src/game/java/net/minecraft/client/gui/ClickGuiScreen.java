package net.minecraft.client.gui;

import com.isacofff.clientbase.Client;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;
import com.isacofff.clientbase.settings.Setting.NumberSetting;
import com.isacofff.clientbase.Category;
import net.lax1dude.eaglercraft.KeyboardConstants;
import net.lax1dude.eaglercraft.Mouse;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Sidebar ClickGUI.
 * Left click = toggle module
 * Right click = expand settings (X/Y position for HUD modules)
 */
public class ClickGuiScreen extends GuiScreen {

    private static final int BG = 0xE01A1A1A;
    private static final int SIDEBAR_BG = 0xE0121212;
    private static final int ACCENT = 0xFFFFAA00;
    private static final int ACCENT_DARK = 0xFFCC8800;
    private static final int MODULE_ON = 0xFFFFAA00;
    private static final int MODULE_OFF = 0xFF333333;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int TEXT_DIM = 0xFFAAAAAA;

    private Category selected = Category.Render;
    private int sidebarWidth = 140;
    private int panelX, panelY, panelW, panelH;

    private int modulesStartX;
    private int modulesStartY;
    private int btnW = 180;
    private int btnH = 22;
    private int gapY = 4;

    private NumberSetting draggingSlider = null;
    private int dragSliderX;
    private int dragSliderW;

    public ClickGuiScreen() {
    }

    @Override
    public void initGui() {
        super.initGui();
        panelW = Math.min(520, this.width - 20);
        panelH = Math.min(480, this.height - 20);
        panelX = (this.width - panelW) / 2;
        panelY = (this.height - panelH) / 2;
        modulesStartX = panelX + sidebarWidth + 12;
        modulesStartY = panelY + 40;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (!Mouse.isButtonDown(0)) {
            draggingSlider = null;
        }
        if (draggingSlider != null) {
            double percent = (mouseX - dragSliderX) / (double) dragSliderW;
            percent = Math.max(0, Math.min(1, percent));
            double raw = draggingSlider.getMin() + percent * (draggingSlider.getMax() - draggingSlider.getMin());
            double inc = draggingSlider.getIncrement();
            double snapped = Math.round(raw / inc) * inc;
            snapped = Math.max(draggingSlider.getMin(), Math.min(draggingSlider.getMax(), snapped));
            draggingSlider.setValue(snapped);
        }

        drawRect(0, 0, this.width, this.height, 0x99000000);
        drawRect(panelX, panelY, panelX + panelW, panelY + panelH, BG);
        drawOutline(panelX, panelY, panelX + panelW, panelY + panelH, ACCENT);

        drawRect(panelX, panelY, panelX + sidebarWidth, panelY + panelH, SIDEBAR_BG);
        fontRendererObj.drawString("Client", panelX + 12, panelY + 12, ACCENT);

        int catY = panelY + 36;
        for (Category cat : Category.values()) {
            boolean sel = cat == selected;
            if (sel) {
                drawRect(panelX, catY - 2, panelX + sidebarWidth, catY + 16, 0x33FFAA00);
                drawRect(panelX, catY - 2, panelX + 3, catY + 16, ACCENT);
            }
            fontRendererObj.drawString(cat.name(), panelX + 14, catY, sel ? ACCENT : TEXT_DIM);
            catY += 20;
        }

        fontRendererObj.drawString(selected.name().toUpperCase(), modulesStartX, panelY + 14, ACCENT);

        ArrayList<Module> mods = Client.INSTANCE.manager.getModulesByCategory(selected);
        int y = modulesStartY;

        if (mods.isEmpty()) {
            fontRendererObj.drawString("No modules here yet.", modulesStartX, y + 8, TEXT_DIM);
        } else {
            for (Module m : mods) {
                boolean on = m.isEnabled();
                boolean hovered = mouseX >= modulesStartX && mouseX <= modulesStartX + btnW
                        && mouseY >= y && mouseY <= y + btnH;

                int color = on ? MODULE_ON : MODULE_OFF;
                if (hovered) color = on ? 0xFFFFCC44 : 0xFF444444;

                drawRect(modulesStartX, y, modulesStartX + btnW, y + btnH, color);
                drawOutline(modulesStartX, y, modulesStartX + btnW, y + btnH, on ? ACCENT_DARK : 0xFF555555);

                String label = m.getName() + (on ? "  ON" : "  OFF");
                if (!m.getSettings().isEmpty()) {
                    label += m.open ? "  [-]" : "  [+]";
                }
                fontRendererObj.drawString(label, modulesStartX + 6, y + 7, TEXT);

                y += btnH + gapY;

                // Expanded settings (for HUD X/Y etc)
                if (m.open && !m.getSettings().isEmpty()) {
                    for (Setting<?> s : m.getSettings()) {
                        drawRect(modulesStartX + 8, y, modulesStartX + btnW, y + btnH, 0xFF222222);

                        if (s instanceof NumberSetting) {
                            NumberSetting ns = (NumberSetting) s;
                            String st = ns.getName() + ": " + ns.getValue().intValue();
                            fontRendererObj.drawString(st, modulesStartX + 12, y + 4, TEXT_DIM);

                            int barX = modulesStartX + 12;
                            int barY = y + 16;
                            int barW = btnW - 28;
                            drawRect(barX, barY, barX + barW, barY + 3, 0xFF444444);
                            double pct = (ns.getValue() - ns.getMin()) / (ns.getMax() - ns.getMin());
                            int fill = (int) (pct * barW);
                            drawRect(barX, barY, barX + fill, barY + 3, ACCENT);
                        } else {
                            fontRendererObj.drawString(s.getName() + ": " + s.getValue(), modulesStartX + 12, y + 7, TEXT_DIM);
                        }

                        y += btnH + gapY;
                    }
                }
            }
        }

        fontRendererObj.drawString("L-Click toggle  |  R-Click settings (X/Y)  |  RShift close",
                panelX + 8, panelY + panelH - 14, TEXT_DIM);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        // Categories
        int catY = panelY + 36;
        for (Category cat : Category.values()) {
            if (mouseX >= panelX && mouseX < panelX + sidebarWidth && mouseY >= catY - 2 && mouseY <= catY + 16) {
                if (mouseButton == 0) selected = cat;
                return;
            }
            catY += 20;
        }

        ArrayList<Module> mods = Client.INSTANCE.manager.getModulesByCategory(selected);
        int y = modulesStartY;

        for (Module m : mods) {
            if (mouseX >= modulesStartX && mouseX <= modulesStartX + btnW && mouseY >= y && mouseY <= y + btnH) {
                if (mouseButton == 0) {
                    m.toggle();
                    this.mc.getSoundHandler().playSound(
                            net.minecraft.client.audio.PositionedSoundRecord.getMasterRecord(
                                    net.minecraft.init.SoundEvents.UI_BUTTON_CLICK, 1.0F));
                } else if (mouseButton == 1 && !m.getSettings().isEmpty()) {
                    m.open = !m.open;
                }
                return;
            }
            y += btnH + gapY;

            if (m.open && !m.getSettings().isEmpty()) {
                for (Setting<?> s : m.getSettings()) {
                    if (s instanceof NumberSetting && mouseButton == 0
                            && mouseX >= modulesStartX + 8 && mouseX <= modulesStartX + btnW
                            && mouseY >= y && mouseY <= y + btnH) {
                        draggingSlider = (NumberSetting) s;
                        dragSliderX = modulesStartX + 12;
                        dragSliderW = btnW - 28;
                        return;
                    }
                    y += btnH + gapY;
                }
            }
        }

        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (keyCode == KeyboardConstants.KEY_ESCAPE || keyCode == KeyboardConstants.KEY_RSHIFT) {
            mc.displayGuiScreen(null);
            Module gui = Client.INSTANCE.manager.getModuleByName("ClickGUI");
            if (gui != null && gui.isEnabled()) gui.toggle();
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private void drawOutline(int x1, int y1, int x2, int y2, int color) {
        drawRect(x1, y1, x2, y1 + 1, color);
        drawRect(x1, y2 - 1, x2, y2, color);
        drawRect(x1, y1, x1 + 1, y2, color);
        drawRect(x2 - 1, y1, x2, y2, color);
    }
}
