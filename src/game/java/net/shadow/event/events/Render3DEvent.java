package net.shadow.event.events;

import net.shadow.event.Event;

public class Render3DEvent extends Event {
    private float partialTicks;
    public Render3DEvent set(float partialTicks) { this.partialTicks = partialTicks; return this; }
    public float getPartialTicks() { return partialTicks; }
}
