package net.shadow.module.settings;

public class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String name, String description, boolean defaultValue) {
        super(name, description, defaultValue);
    }
    public BooleanSetting(String name, boolean defaultValue) { this(name, "", defaultValue); }
    public boolean isEnabled() { return getValue(); }
    public void toggle() { setValue(!getValue()); }
    @Override public String serialize() { return Boolean.toString(getValue()); }
    @Override public void deserialize(String raw) { setValue(Boolean.parseBoolean(raw)); }
}
