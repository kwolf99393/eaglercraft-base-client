package net.shadow.module.impl.misc;

import net.shadow.core.ClientCore;
import net.shadow.event.events.ChatReceiveEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class ChatFilter extends Module {
    public ChatFilter() { super("ChatFilter", "Hide repetitive system and spam messages", Category.MISC); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(ChatReceiveEvent.class, event -> {
            String message = event.getMessage();
            String normalized = message.replaceAll("§.", "").trim().toLowerCase();
            if (normalized.isEmpty() || normalized.matches("(.)\\1{7,}")
                    || normalized.startsWith("[ad]") || normalized.startsWith("[advert]")) {
                event.setCancelled(true);
            }
        }, this);
    }
}
