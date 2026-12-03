package net.minecraft.client.gui;

import com.isacofff.clientbase.Client;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.Category;
import net.lax1dude.eaglercraft.KeyboardConstants;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Modern sidebar ClickGUI - Ranked / Lunar style.
 * Left = categories, right = big ON/OFF module buttons.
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

    // Start on Render so Fullbright is visible right away
    private Category selected = Category.Render;
    private int sidebarWidth = 140;
    private int panelX, panelY, panelW, panelH;

    // Stored so click detection matches exactly what was drawn
    private int modulesStartX;
    private int modulesStartY;
    private int btnW = 160;
    private int btnH = 28;
    private int gapX = 10;
    private int gapY = 10;
    private int columns = 3;

    public ClickGuiScreen() {
    }

    @Override
    public void initGui() {
        super.initGui();
        panelW = Math.min(740, this.width - 20);
        panelH = Math.min(500, this.height - 20);
        panelX = (this.width - panelW) / 2;
        panelY = (this.height - panelH) / 2;

        modulesStartX = panelX + sidebarWidth + 16;
        modulesStartY = panelY + 42;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawRect(0, 0, this.width, this.height, 0x99000000);

        drawRect(panelX, panelY, panelX + panelW, panelY + panelH, BG);
        drawOutline(panelX, panelY, panelX + panelW, panelY + panelH, ACCENT);

        // Sidebar
        drawRect(panelX, panelY, panelX + sidebarWidth, panelY + panelH, SIDEBAR_BG);
        fontRendererObj.drawString("Ranked", panelX + 12, panelY + 12, ACCENT);

        int catY = panelY + 36;
        for (Category cat : Category.values()) {
            boolean sel = cat == selected;
            if (sel) {
                drawRect(panelX, catY - 2, panelX + sidebarWidth, catY + 16, 0x33FFAA00);
                drawRect(panelX, catY - 2, panelX + 3, catY + 16, ACCENT);
            }
            // highlight on hover
            if (mouseX >= panelX && mouseX < panelX + sidebarWidth && mouseY >= catY - 2 && mouseY <= catY + 16 && !sel) {
                drawRect(panelX, catY - 2, panelX + sidebarWidth, catY + 16, 0x22FFFFFF);
            }
            fontRendererObj.drawString(cat.name(), panelX + 14, catY, sel ? ACCENT : TEXT_DIM);
            catY += 20;
        }

        // Content header
        int contentX = modulesStartX;
        fontRendererObj.drawString(selected.name().toUpperCase(), contentX, panelY + 14, ACCENT);

        ArrayList<Module> mods = Client.INSTANCE.manager.getModulesByCategory(selected);

        if (mods.isEmpty()) {
            fontRendererObj.drawString("No modules in this category yet.", contentX, modulesStartY + 10, TEXT_DIM);
        } else {
            int col = 0;
            int row = 0;

            for (Module m : mods) {
                int bx = modulesStartX + col * (btnW + gapX);
                int by = modulesStartY + row * (btnH + gapY);

                boolean hovered = mouseX >= bx && mouseX <= bx + btnW && mouseY >= by && mouseY <= by + btnH;
                boolean on = m.isEnabled();

                int color = on ? MODULE_ON : MODULE_OFF;
                if (hovered) {
                    color = on ? 0xFFFFCC44 : 0xFF555555;
                }

                drawRect(bx, by, bx + btnW, by + btnH, color);
                drawOutline(bx, by, bx + btnW, by + btnH, on ? ACCENT_DARK : 0xFF666666);

                String label = m.getName() + (on ? "  ON" : "  OFF");
                int tw = fontRendererObj.getStringWidth(label);
                fontRendererObj.drawString(label, bx + (btnW - tw) / 2, by + (btnH - 8) / 2, TEXT);

                col++;
                if (col >= columns) {
                    col = 0;
                    row++;
                }
            }
        }

        fontRendererObj.drawString("Right Shift = close  |  Click a button to toggle", panelX + 12, panelY + panelH - 16, TEXT_DIM);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton != 0) {
            super.mouseClicked(mouseX, mouseY, mouseButton);
            return;
        }

        // Category clicks
        int catY = panelY + 36;
        for (Category cat : Category.values()) {
            if (mouseX >= panelX && mouseX < panelX + sidebarWidth && mouseY >= catY - 2 && mouseY <= catY + 16) {
                selected = cat;
                return;
            }
            catY += 20;
        }

        // Module button clicks - use the exact same layout math as draw
        ArrayList<Module> mods = Client.INSTANCE.manager.getModulesByCategory(selected);
        int col = 0;
        int row = 0;

        for (Module m : mods) {
            int bx = modulesStartX + col * (btnW + gapX);
            int by = modulesStartY + row * (btnH + gapY);

            if (mouseX >= bx && mouseX <= bx + btnW && mouseY >= by && mouseY <= by + btnH) {
                m.toggle();
                // play a click sound so the user knows it registered
                this.mc.getSoundHandler().playSound(
                    net.minecraft.client.audio.PositionedSoundRecord.getMasterRecord(
                        net.minecraft.init.SoundEvents.UI_BUTTON_CLICK, 1.0F));
                return;
            }

            col++;
            if (col >= columns) {
                col = 0;
                row++;
            }
        }

        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (keyCode == KeyboardConstants.KEY_ESCAPE || keyCode == KeyboardConstants.KEY_RSHIFT) {
            mc.displayGuiScreen(null);
            Module gui = Client.INSTANCE.manager.getModuleByName("ClickGUI");
            if (gui != null && gui.isEnabled()) {
                gui.toggle();
            }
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
