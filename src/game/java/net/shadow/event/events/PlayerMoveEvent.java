package net.shadow.event.events;

import net.shadow.event.Event;

public class PlayerMoveEvent extends Event {
    public double x, y, z;
    public PlayerMoveEvent set(double x, double y, double z) { this.x = x; this.y = y; this.z = z; return this; }
    @Override public boolean isCancellable() { return true; }
}
