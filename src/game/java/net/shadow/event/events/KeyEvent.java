package net.shadow.event.events;

import net.shadow.event.Event;

public class KeyEvent extends Event {
    private int key;
    private boolean pressed;
    public KeyEvent set(int key, boolean pressed) { this.key = key; this.pressed = pressed; return this; }
    public int getKey() { return key; }
    public boolean isPressed() { return pressed; }
}
