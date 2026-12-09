package net.shadow.util;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class NotificationManager {
    public static final class Note {
        public final String text;
        public final long expireAt;
        public Note(String text, long durationMs) {
            this.text = text;
            this.expireAt = System.currentTimeMillis() + durationMs;
        }
    }

    private final List<Note> notes = new ArrayList<>();

    public void notify(String text, long durationMs) {
        notes.add(new Note(text, durationMs));
    }

    public List<Note> getActive() {
        long now = System.currentTimeMillis();
        Iterator<Note> it = notes.iterator();
        while (it.hasNext()) {
            if (it.next().expireAt < now) it.remove();
        }
        return notes;
    }
}
