package net.shadow.module.impl.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.settings.KeyBinding;

public class Keystrokes extends HudModule {
    public Keystrokes() {
        super("Keystrokes", "WASD key display", 2, 90);
    }

    @Override public int width(Minecraft mc) { return 62; }
    @Override public int height(Minecraft mc) { return 41; }

    @Override public void draw(Minecraft mc, int x, int y) {
        key(mc, "W", mc.gameSettings.keyBindForward, x + 21, y);
        key(mc, "A", mc.gameSettings.keyBindLeft, x, y + 21);
        key(mc, "S", mc.gameSettings.keyBindBack, x + 21, y + 21);
        key(mc, "D", mc.gameSettings.keyBindRight, x + 42, y + 21);
    }

    private void key(Minecraft mc, String label, KeyBinding bind, int x, int y) {
        Gui.drawRect(x, y, x + 20, y + 20, bind.isKeyDown() ? 0xCCFFFFFF : 0x88000000);
        mc.fontRendererObj.drawStringWithShadow(label, x + 7, y + 6, 0x55FFFF);
    }
}
