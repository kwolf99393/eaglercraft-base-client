package net.shadow.module.impl.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGameOver;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class AutoRespawn extends Module {
    public AutoRespawn() { super("AutoRespawn", "Auto respawn on death", Category.PLAYER); }
    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, e -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.currentScreen instanceof GuiGameOver) {
                mc.player.respawnPlayer();
                mc.displayGuiScreen(null);
            }
        }, this);
    }
}
