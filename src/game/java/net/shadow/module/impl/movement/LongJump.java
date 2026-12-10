package net.shadow.module.impl.movement;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;

public class LongJump extends Module {
    private final NumberSetting boost = new NumberSetting("Boost", 1.8, 1.0, 3.0, 0.1);
    private boolean launched;

    public LongJump() {
        super("LongJump", "Boost the next jump", Category.MOVEMENT);
        addSetting(boost);
    }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.player.movementInput == null || mc.gameSettings == null) return;
            if (!mc.gameSettings.keyBindJump.isKeyDown()) launched = false;
            if (mc.player.onGround && mc.gameSettings.keyBindJump.isKeyDown()
                    && (mc.player.moveForward != 0.0F || mc.player.moveStrafing != 0.0F)
                    && !launched) {
                mc.player.jump();
                mc.player.motionX *= boost.getValue();
                mc.player.motionZ *= boost.getValue();
                launched = true;
            }
        }, this);
    }
}
