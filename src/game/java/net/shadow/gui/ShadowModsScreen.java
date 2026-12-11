package net.shadow.gui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.shadow.core.ClientCore;
import net.shadow.module.Module;
import net.shadow.module.impl.hud.HudModule;

import java.util.ArrayList;
import java.util.List;

public class ShadowModsScreen extends GuiScreen {
    private final GuiScreen parent;
    private final List<Module> mods = new ArrayList<>();

    public ShadowModsScreen(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void initGui() {
        buttonList.clear();
        mods.clear();
        for (Module m : ClientCore.getInstance().getModuleManager().getModules()) {
            if (!(m instanceof HudModule) && !m.getName().matches("NoWeather|NoHurtCam|ChatFilter")) continue;
            int i = mods.size();
            mods.add(m);
            buttonList.add(new GuiButton(i, width / 2 - 154 + (i % 2) * 158, 34 + (i / 2) * 22, 150, 20, label(m)));
        }
        buttonList.add(new GuiButton(100, width / 2 - 75, height - 28, 150, 20, "Done"));
    }

    private String label(Module m) {
        return m.getName() + (m.isEnabled() ? ": ON" : ": OFF");
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 100) {
            ClientCore.getInstance().getConfigManager().save();
            mc.displayGuiScreen(parent);
            return;
        }
        Module m = mods.get(button.id);
        m.setEnabled(!m.isEnabled());
        button.displayString = label(m);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawGradientRect(0, 0, width, height, 0xFF02040A, 0xFF0B2559);
        drawCenteredString(fontRendererObj, "Shadow Mods", width / 2, 18, 0xFF55AAFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}
