package net.shadow.module.settings;

public class ColorSetting extends Setting<Integer> {
    public ColorSetting(String name, String description, int defaultValue) {
        super(name, description, defaultValue);
    }
    public ColorSetting(String name, int defaultValue) { this(name, "", defaultValue); }
    @Override public String serialize() { return Integer.toHexString(getValue()); }
    @Override public void deserialize(String raw) {
        try {
            String s = raw.startsWith("0x") || raw.startsWith("0X") ? raw.substring(2) : raw;
            setValue((int) Long.parseLong(s, 16));
        } catch (NumberFormatException ignored) {}
    }
}
