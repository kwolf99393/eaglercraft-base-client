package net.shadow.module.impl.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketPlayer;
import net.shadow.core.ClientCore;
import net.shadow.event.events.PacketSendEvent;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;

import java.util.ArrayList;
import java.util.List;

public class FakeLag extends Module {
    private final NumberSetting delay = new NumberSetting("Delay", 500.0, 100.0, 2000.0, 100.0);
    private final List<Packet<?>> queue = new ArrayList<>();
    private long lastFlush;
    private boolean flushing;

    public FakeLag() {
        super("FakeLag", "Briefly buffer outgoing movement updates", Category.MISC);
        addSetting(delay);
    }

    @Override protected void registerListeners() {
        queue.clear();
        lastFlush = System.currentTimeMillis();
        ClientCore.getInstance().getEventBus().register(PacketSendEvent.class, event -> {
            if (!flushing && event.getPacket() instanceof CPacketPlayer) {
                queue.add(event.getPacket());
                event.setCancelled(true);
            }
        }, this);
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            if (System.currentTimeMillis() - lastFlush >= delay.getValue()) flush();
        }, this);
    }

    private void flush() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.player.connection == null || queue.isEmpty()) return;
        flushing = true;
        try {
            for (Packet<?> packet : queue) mc.player.connection.sendPacket(packet);
        } finally {
            queue.clear();
            flushing = false;
            lastFlush = System.currentTimeMillis();
        }
    }

    @Override protected void onDisable() { flush(); }
}
