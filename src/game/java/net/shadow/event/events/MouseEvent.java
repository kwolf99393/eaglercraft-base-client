package net.shadow.event.events;

import net.shadow.event.Event;

public class MouseEvent extends Event {
    private int button;
    private boolean pressed;
    public MouseEvent set(int button, boolean pressed) { this.button = button; this.pressed = pressed; return this; }
    public int getButton() { return button; }
    public boolean isPressed() { return pressed; }
    @Override public boolean isCancellable() { return true; }
}
