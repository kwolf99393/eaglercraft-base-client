package net.shadow.module.impl.player;

import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumHand;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class FastUse extends Module {
    public FastUse() { super("FastUse", "Reduce item-use click delay", Category.PLAYER); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.world == null || mc.gameSettings == null
                    || !mc.gameSettings.keyBindUseItem.isKeyDown()) return;
            mc.setRightClickDelay(0);
            if (!mc.player.isHandActive()) {
                mc.playerController.processRightClick(mc.player, mc.world, EnumHand.MAIN_HAND);
            }
        }, this);
    }
}
