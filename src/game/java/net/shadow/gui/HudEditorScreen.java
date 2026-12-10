package net.shadow.gui;

import net.minecraft.client.gui.GuiScreen;
import net.shadow.core.ClientCore;
import net.shadow.module.Module;
import net.shadow.module.impl.hud.HudModule;

import java.io.IOException;

public class HudEditorScreen extends GuiScreen {
    private HudModule dragging;
    private int grabX, grabY;

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (dragging != null) dragging.moveTo(mouseX - grabX, mouseY - grabY);
        for (Module m : ClientCore.getInstance().getModuleManager().getEnabledModules()) {
            if (!(m instanceof HudModule)) continue;
            HudModule h = (HudModule) m;
            int x = h.x(mc), y = h.y(mc);
            drawRect(x - 2, y - 2, x + h.width(mc) + 2, y + h.height(mc) + 2, 0x4455FFFF);
        }
        drawCenteredString(fontRendererObj, "Drag the boxes. Esc to finish.", width / 2, height / 2, 0xFFFFFF);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        for (Module m : ClientCore.getInstance().getModuleManager().getEnabledModules()) {
            if (!(m instanceof HudModule)) continue;
            HudModule h = (HudModule) m;
            int x = h.x(mc), y = h.y(mc);
            if (mouseX >= x - 2 && mouseX <= x + h.width(mc) + 2 && mouseY >= y - 2 && mouseY <= y + h.height(mc) + 2) {
                dragging = h;
                grabX = mouseX - x;
                grabY = mouseY - y;
            }
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        dragging = null;
    }

    @Override
    public void onGuiClosed() {
        ClientCore.getInstance().getConfigManager().save();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
