package net.minecraft.client.gui;

import com.isacofff.clientbase.Client;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;
import com.isacofff.clientbase.settings.Setting.BooleanSetting;
import com.isacofff.clientbase.settings.Setting.ModeSetting;
import com.isacofff.clientbase.settings.Setting.NumberSetting;
import com.isacofff.clientbase.Category;
import net.lax1dude.eaglercraft.Keyboard;
import net.lax1dude.eaglercraft.KeyboardConstants;
import net.lax1dude.eaglercraft.Mouse;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Modern sidebar ClickGUI inspired by Lunar / Eaglercraft Ranked style.
 * Left side = categories, right side = modules as big ON/OFF toggles.
 */
public class ClickGuiScreen extends GuiScreen {

    private static final int BG = 0xE01A1A1A;
    private static final int SIDEBAR_BG = 0xE0121212;
    private static final int ACCENT = 0xFFFFAA00;          // orange/yellow like the screenshots
    private static final int ACCENT_DARK = 0xFFCC8800;
    private static final int MODULE_ON = 0xFFFFAA00;
    private static final int MODULE_OFF = 0xFF333333;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int TEXT_DIM = 0xFFAAAAAA;

    private Category selected = Category.Home;
    private int sidebarWidth = 140;
    private int panelX, panelY, panelW, panelH;

    public ClickGuiScreen() {
    }

    @Override
    public void initGui() {
        super.initGui();
        // Center a large panel
        panelW = Math.min(720, this.width - 40);
        panelH = Math.min(480, this.height - 40);
        panelX = (this.width - panelW) / 2;
        panelY = (this.height - panelH) / 2;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        // Dark overlay
        drawRect(0, 0, this.width, this.height, 0x99000000);

        // Main panel background
        drawRect(panelX, panelY, panelX + panelW, panelY + panelH, BG);
        drawOutline(panelX, panelY, panelX + panelW, panelY + panelH, ACCENT);

        // Left sidebar
        drawRect(panelX, panelY, panelX + sidebarWidth, panelY + panelH, SIDEBAR_BG);

        // Title
        fontRendererObj.drawString("Ranked", panelX + 12, panelY + 12, ACCENT);

        // Categories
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

        // Right content area - modules
        int contentX = panelX + sidebarWidth + 16;
        int contentY = panelY + 20;
        int contentW = panelW - sidebarWidth - 32;

        fontRendererObj.drawString(selected.name().toUpperCase(), contentX, contentY, ACCENT);
        contentY += 18;

        ArrayList<Module> mods = Client.INSTANCE.manager.getModulesByCategory(selected);
        if (mods.isEmpty()) {
            fontRendererObj.drawString("No modules in this category yet.", contentX, contentY + 10, TEXT_DIM);
        } else {
            int col = 0;
            int row = 0;
            int btnW = 160;
            int btnH = 22;
            int gap = 8;

            for (Module m : mods) {
                int bx = contentX + col * (btnW + gap);
                int by = contentY + row * (btnH + gap);

                // Toggle button
                int color = m.isEnabled() ? MODULE_ON : MODULE_OFF;
                drawRect(bx, by, bx + btnW, by + btnH, color);
                drawOutline(bx, by, bx + btnW, by + btnH, m.isEnabled() ? ACCENT_DARK : 0xFF555555);

                String label = m.getName() + (m.isEnabled() ? "  ON" : "  OFF");
                int tw = fontRendererObj.getStringWidth(label);
                fontRendererObj.drawString(label, bx + (btnW - tw) / 2, by + 7, TEXT);

                col++;
                if (col > 2) {
                    col = 0;
                    row++;
                }
            }
        }

        // Footer tip
        fontRendererObj.drawString("Right Shift to open/close  |  Click modules to toggle", panelX + 12, panelY + panelH - 16, TEXT_DIM);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        // Category clicks
        int catY = panelY + 36;
        for (Category cat : Category.values()) {
            if (mouseX >= panelX && mouseX <= panelX + sidebarWidth && mouseY >= catY - 2 && mouseY <= catY + 16) {
                selected = cat;
                return;
            }
            catY += 20;
        }

        // Module toggles
        if (mouseX > panelX + sidebarWidth) {
            ArrayList<Module> mods = Client.INSTANCE.manager.getModulesByCategory(selected);
            int contentX = panelX + sidebarWidth + 16;
            int contentY = panelY + 38;
            int btnW = 160;
            int btnH = 22;
            int gap = 8;
            int col = 0;
            int row = 0;

            for (Module m : mods) {
                int bx = contentX + col * (btnW + gap);
                int by = contentY + row * (btnH + gap);

                if (mouseX >= bx && mouseX <= bx + btnW && mouseY >= by && mouseY <= by + btnH) {
                    m.toggle();
                    return;
                }

                col++;
                if (col > 2) {
                    col = 0;
                    row++;
                }
            }
        }

        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (keyCode == KeyboardConstants.KEY_ESCAPE || keyCode == KeyboardConstants.KEY_RSHIFT) {
            mc.displayGuiScreen(null);
            // also disable the ClickGui module so it stays in sync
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
