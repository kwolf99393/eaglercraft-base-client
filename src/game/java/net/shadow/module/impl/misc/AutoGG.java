package net.shadow.module.impl.misc;
import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.ChatReceiveEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
public class AutoGG extends Module {
    private long last;
    public AutoGG() { super("AutoGG", "Says gg when a match ends", Category.MISC); }
    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(ChatReceiveEvent.class, e -> {
            String m = e.getMessage().replaceAll("\u00a7.", "").toLowerCase();
            if (m.contains(":") && !m.startsWith("winner")) return;
            if (m.contains(">")) return;
            if (!(m.contains("winner") || m.contains("won the game") || m.contains("game over"))) return;
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || System.currentTimeMillis() - last < 30000L) return;
            last = System.currentTimeMillis();
            mc.player.sendChatMessage("gg");
        }, this);
    }
}
