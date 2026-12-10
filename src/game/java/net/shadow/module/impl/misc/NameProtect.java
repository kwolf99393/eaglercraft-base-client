package net.shadow.module.impl.misc;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.ChatReceiveEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class NameProtect extends Module {
    public NameProtect() { super("NameProtect", "Replace your name in received chat", Category.MISC); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(ChatReceiveEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null) return;
            event.setMessage(event.getMessage().replace(mc.player.getName(), "You"));
        }, this);
    }
}
