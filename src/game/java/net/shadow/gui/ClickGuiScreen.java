package net.shadow.gui;

import net.minecraft.client.gui.GuiScreen;
import net.shadow.core.ClientCore;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.BooleanSetting;
import net.shadow.module.settings.ModeSetting;
import net.shadow.module.settings.NumberSetting;
import net.shadow.module.settings.Setting;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClickGuiScreen extends GuiScreen {
    private final Map<Category, Integer> panelX = new HashMap<>();
    private final Map<Category, Boolean> expanded = new HashMap<>();
    private Module expandedModule;

    public ClickGuiScreen() {
        int x = 20;
        for (Category c : Category.values()) {
            panelX.put(c, x);
            expanded.put(c, true);
            x += 110;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        int y0 = 20;
        for (Category cat : Category.values()) {
            int px = panelX.getOrDefault(cat, 20);
            drawRect(px, y0, px + 100, y0 + 14, 0xDD111111);
            this.fontRendererObj.drawStringWithShadow(cat.displayName, px + 4, y0 + 3, 0x55FFFF);
            if (!expanded.getOrDefault(cat, true)) continue;
            List<Module> mods = ClientCore.getInstance().getModuleManager().getModulesByCategory(cat);
            int my = y0 + 14;
            for (Module m : mods) {
                int bg = m.isEnabled() ? 0xAA115511 : 0xAA222222;
                drawRect(px, my, px + 100, my + 12, bg);
                this.fontRendererObj.drawStringWithShadow(m.getName(), px + 3, my + 2, 0xFFFFFF);
                if (expandedModule == m) {
                    int sy = my + 12;
                    for (Setting<?> s : m.getSettings()) {
                        drawRect(px, sy, px + 100, sy + 11, 0xAA000000);
                        this.fontRendererObj.drawStringWithShadow(s.getName() + ": " + s.serialize(), px + 3, sy + 1, 0xAAAAAA);
                        sy += 11;
                    }
                    my = sy - 12;
                }
                my += 12;
            }
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        int y0 = 20;
        for (Category cat : Category.values()) {
            int px = panelX.getOrDefault(cat, 20);
            if (mouseX >= px && mouseX <= px + 100 && mouseY >= y0 && mouseY <= y0 + 14) {
                if (mouseButton == 1) expanded.put(cat, !expanded.getOrDefault(cat, true));
                return;
            }
            if (!expanded.getOrDefault(cat, true)) continue;
            List<Module> mods = ClientCore.getInstance().getModuleManager().getModulesByCategory(cat);
            int my = y0 + 14;
            for (Module m : mods) {
                if (mouseX >= px && mouseX <= px + 100 && mouseY >= my && mouseY <= my + 12) {
                    if (mouseButton == 0) m.toggle();
                    else if (mouseButton == 1) expandedModule = (expandedModule == m) ? null : m;
                    return;
                }
                if (expandedModule == m) {
                    int sy = my + 12;
                    for (Setting<?> s : m.getSettings()) {
                        if (mouseX >= px && mouseX <= px + 100 && mouseY >= sy && mouseY <= sy + 11) {
                            if (s instanceof BooleanSetting) ((BooleanSetting) s).toggle();
                            else if (s instanceof ModeSetting) ((ModeSetting) s).cycle();
                            else if (s instanceof NumberSetting) {
                                NumberSetting ns = (NumberSetting) s;
                                ns.setValue(ns.getValue() + (mouseButton == 0 ? ns.getStep() : -ns.getStep()));
                            }
                            return;
                        }
                        sy += 11;
                    }
                    my = sy - 12;
                }
                my += 12;
            }
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
