package net.shadow.event;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public final class EventBus {
    public static final int PRIORITY_HIGHEST = 0;
    public static final int PRIORITY_HIGH = 1;
    public static final int PRIORITY_NORMAL = 2;
    public static final int PRIORITY_LOW = 3;
    public static final int PRIORITY_LOWEST = 4;

    private static final class ListenerEntry<T extends Event> {
        final Consumer<T> consumer;
        final int priority;
        final Object owner;
        ListenerEntry(Consumer<T> consumer, int priority, Object owner) {
            this.consumer = consumer; this.priority = priority; this.owner = owner;
        }
    }

    private final Map<Class<? extends Event>, List<ListenerEntry<?>>> listeners = new HashMap<>();

    public <T extends Event> void register(Class<T> type, Consumer<T> consumer, int priority, Object owner) {
        List<ListenerEntry<?>> list = listeners.computeIfAbsent(type, k -> new ArrayList<>());
        list.add(new ListenerEntry<>(consumer, priority, owner));
        list.sort(Comparator.comparingInt(e -> e.priority));
    }

    public <T extends Event> void register(Class<T> type, Consumer<T> consumer) {
        register(type, consumer, PRIORITY_NORMAL, null);
    }

    public <T extends Event> void register(Class<T> type, Consumer<T> consumer, Object owner) {
        register(type, consumer, PRIORITY_NORMAL, owner);
    }

    public void unregister(Object owner) {
        if (owner == null) return;
        for (List<ListenerEntry<?>> list : listeners.values()) {
            list.removeIf(e -> e.owner == owner);
        }
    }

    public void clear() { listeners.clear(); }

    @SuppressWarnings("unchecked")
    public <T extends Event> T post(T event) {
        List<ListenerEntry<?>> list = listeners.get(event.getClass());
        if (list == null || list.isEmpty()) return event;
        ListenerEntry<?>[] snapshot = list.toArray(new ListenerEntry<?>[0]);
        for (ListenerEntry<?> entry : snapshot) {
            if (event.isCancelled() && event.isCancellable()) break;
            ((Consumer<T>) entry.consumer).accept(event);
        }
        return event;
    }
}
