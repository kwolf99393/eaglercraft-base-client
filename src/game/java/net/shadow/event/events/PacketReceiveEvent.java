package net.shadow.event.events;

import net.minecraft.network.Packet;
import net.shadow.event.Event;

public class PacketReceiveEvent extends Event {
    private Packet<?> packet;
    public PacketReceiveEvent set(Packet<?> packet) { this.packet = packet; return this; }
    public Packet<?> getPacket() { return packet; }
    public void setPacket(Packet<?> packet) { this.packet = packet; }
    @Override public boolean isCancellable() { return true; }
}
