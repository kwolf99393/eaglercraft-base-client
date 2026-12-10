package net.shadow.module.impl.player;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class FastBreak extends Module {
    public FastBreak() { super("FastBreak", "Remove block breaking delay", Category.PLAYER); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.playerController != null && mc.gameSettings != null
                    && mc.gameSettings.keyBindAttack.isKeyDown()) mc.playerController.setBlockHitDelay(0);
        }, this);
    }
}
