package net.shadow.module.impl.misc;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;

public class Spammer extends Module {
    private final NumberSetting delay = new NumberSetting("Delay", 5.0, 2.0, 60.0, 1.0);
    private long lastSend;

    public Spammer() {
        super("Spammer", "Send a short periodic chat message", Category.MISC);
        addSetting(delay);
    }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            long now = System.currentTimeMillis();
            if (mc.player != null && mc.currentScreen == null && now - lastSend >= delay.getValue() * 1000.0) {
                mc.player.sendChatMessage("Hello!");
                lastSend = now;
            }
        }, this);
    }
}
