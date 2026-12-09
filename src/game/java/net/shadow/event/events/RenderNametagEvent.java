package net.shadow.event.events;

import net.minecraft.entity.Entity;
import net.shadow.event.Event;

public class RenderNametagEvent extends Event {
    private Entity entity;
    private String name;
    public RenderNametagEvent set(Entity entity, String name) { this.entity = entity; this.name = name; return this; }
    public Entity getEntity() { return entity; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    @Override public boolean isCancellable() { return true; }
}
