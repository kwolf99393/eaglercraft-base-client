package net.shadow.module.settings;

public class KeybindSetting extends Setting<Integer> {
    public KeybindSetting(String name, String description, int defaultKey) {
        super(name, description, defaultKey);
    }
    public int getKey() { return getValue(); }
    public void setKey(int key) { setValue(key); }
    @Override public String serialize() { return Integer.toString(getValue()); }
    @Override public void deserialize(String raw) {
        try { setValue(Integer.parseInt(raw)); } catch (NumberFormatException ignored) {}
    }
}
