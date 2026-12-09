package net.shadow.module.impl.movement;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.BooleanSetting;

public class Sprint extends Module {
    private final BooleanSetting omni = new BooleanSetting("Omni", true);

    public Sprint() {
        super("Sprint", "Omnidirectional sprint", Category.MOVEMENT);
        addSetting(omni);
    }

    @Override
    protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, e -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.gameSettings == null) return;
            if (mc.player.isSneaking() || mc.player.isElytraFlying()) return;
            if (mc.player.getFoodStats().getFoodLevel() <= 6) return;
            boolean forward = mc.gameSettings.keyBindForward.isKeyDown();
            boolean back = mc.gameSettings.keyBindBack.isKeyDown();
            boolean left = mc.gameSettings.keyBindLeft.isKeyDown();
            boolean right = mc.gameSettings.keyBindRight.isKeyDown();
            if (omni.isEnabled()) {
                if (forward || back || left || right) mc.player.setSprinting(true);
            } else if (forward) {
                mc.player.setSprinting(true);
            }
        }, this);
    }
}
