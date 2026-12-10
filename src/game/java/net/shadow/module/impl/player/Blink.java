package net.shadow.module.impl.player;

import net.minecraft.client.Minecraft;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketPlayer;
import net.shadow.core.ClientCore;
import net.shadow.event.events.PacketSendEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

import java.util.ArrayList;
import java.util.List;

public class Blink extends Module {
    private final List<Packet<?>> packets = new ArrayList<>();

    public Blink() { super("Blink", "Buffer outgoing movement packets", Category.PLAYER); }

    @Override protected void registerListeners() {
        packets.clear();
        ClientCore.getInstance().getEventBus().register(PacketSendEvent.class, event -> {
            if (event.getPacket() instanceof CPacketPlayer) {
                packets.add(event.getPacket());
                event.setCancelled(true);
            }
        }, this);
    }

    @Override protected void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player != null && mc.player.connection != null) {
            for (Packet<?> packet : packets) mc.player.connection.sendPacket(packet);
        }
        packets.clear();
    }
}
