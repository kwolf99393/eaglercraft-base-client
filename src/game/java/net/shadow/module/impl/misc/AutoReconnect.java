package net.shadow.module.impl.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiDisconnected;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.ServerData;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;

public class AutoReconnect extends Module {
    private final NumberSetting delay = new NumberSetting("Delay", 5.0, 1.0, 60.0, 1.0);
    private long disconnectedAt;
    private boolean wasDisconnected;

    public AutoReconnect() {
        super("AutoReconnect", "Reconnect to the last multiplayer server", Category.MISC);
        addSetting(delay);
    }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (!(mc.currentScreen instanceof GuiDisconnected)) {
                wasDisconnected = false;
                return;
            }
            if (!wasDisconnected) {
                disconnectedAt = System.currentTimeMillis();
                wasDisconnected = true;
            }
            ServerData server = mc.getCurrentServerData();
            if (server != null && System.currentTimeMillis() - disconnectedAt >= delay.getValue() * 1000.0) {
                mc.displayGuiScreen(new GuiConnecting(new GuiMainMenu(), mc, server));
                wasDisconnected = false;
            }
        }, this);
    }
}
