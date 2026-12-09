package net.shadow.event.events;

import net.minecraft.entity.Entity;
import net.shadow.event.Event;

public class AttackEvent extends Event {
    private Entity target;
    public AttackEvent set(Entity target) { this.target = target; return this; }
    public Entity getTarget() { return target; }
    @Override public boolean isCancellable() { return true; }
}
