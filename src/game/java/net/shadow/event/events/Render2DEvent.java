package net.shadow.event.events;

import net.shadow.event.Event;

public class Render2DEvent extends Event {
    private float partialTicks;
    public Render2DEvent set(float partialTicks) { this.partialTicks = partialTicks; return this; }
    public float getPartialTicks() { return partialTicks; }
}
