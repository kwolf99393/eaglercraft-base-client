package net.shadow.event.events;

import net.minecraft.network.Packet;
import net.shadow.event.Event;

public class PacketSendEvent extends Event {
    private Packet<?> packet;
    public PacketSendEvent set(Packet<?> packet) { this.packet = packet; return this; }
    public Packet<?> getPacket() { return packet; }
    public void setPacket(Packet<?> packet) { this.packet = packet; }
    @Override public boolean isCancellable() { return true; }
}
