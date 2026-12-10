package net.shadow.module.impl.player;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class AntiHunger extends Module {
    public AntiHunger() { super("AntiHunger", "Prevent sprint-related hunger drain", Category.PLAYER); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player != null) mc.player.setSprinting(false);
        }, this);
    }
}
