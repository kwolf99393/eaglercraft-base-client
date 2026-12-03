package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;

public class AutoSprint extends Module {

    public AutoSprint() {
        super("Auto Sprint", Category.Movement);
        this.description = "Automatically sprints when moving forward.";
    }

    @Override
    public void onUpdate() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player != null && mc.player.movementInput != null) {
            if (mc.player.movementInput.moveForward > 0 && !mc.player.isSneaking() && !mc.player.isCollidedHorizontally) {
                KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), true);
                mc.player.setSprinting(true);
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        // leave sprint state alone on disable
    }
}
