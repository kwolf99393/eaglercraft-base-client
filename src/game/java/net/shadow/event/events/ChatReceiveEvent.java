package net.shadow.event.events;

import net.shadow.event.Event;

public class ChatReceiveEvent extends Event {
    private String message;
    public ChatReceiveEvent set(String message) { this.message = message; return this; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    @Override public boolean isCancellable() { return true; }
}
