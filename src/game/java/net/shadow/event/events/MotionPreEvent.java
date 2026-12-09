package net.shadow.event.events;

import net.shadow.event.Event;

public class MotionPreEvent extends Event {
    @Override public boolean isCancellable() { return true; }
}
