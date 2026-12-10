package net.shadow.module.impl.movement;

import net.lax1dude.eaglercraft.Keyboard;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class InventoryMove extends Module {
    public InventoryMove() { super("InventoryMove", "Move while a GUI is open", Category.MOVEMENT); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.gameSettings == null || mc.currentScreen == null
                    || mc.currentScreen.doesGuiPauseGame()) return;
            sync(mc.gameSettings.keyBindForward);
            sync(mc.gameSettings.keyBindBack);
            sync(mc.gameSettings.keyBindLeft);
            sync(mc.gameSettings.keyBindRight);
            sync(mc.gameSettings.keyBindJump);
        }, this);
    }

    private void sync(KeyBinding key) {
        int code = key.getKeyCode();
        if (code > 0 && code < 256) KeyBinding.setKeyBindState(code, Keyboard.isKeyDown(code));
    }
}
