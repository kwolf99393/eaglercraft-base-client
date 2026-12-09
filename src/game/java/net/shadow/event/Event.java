package net.shadow.event;

public abstract class Event {
    private boolean cancelled;
    public boolean isCancelled() { return cancelled; }
    public void setCancelled(boolean cancelled) {
        if (isCancellable()) this.cancelled = cancelled;
    }
    public boolean isCancellable() { return false; }
}
