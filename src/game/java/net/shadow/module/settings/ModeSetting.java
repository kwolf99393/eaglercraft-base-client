package net.shadow.module.settings;

import java.util.Arrays;
import java.util.List;

public class ModeSetting extends Setting<String> {
    private final List<String> modes;

    public ModeSetting(String name, String defaultValue, String... modes) {
        super(name, "", defaultValue);
        this.modes = Arrays.asList(modes);
        if (!this.modes.contains(defaultValue) && !this.modes.isEmpty()) {
            super.setValue(this.modes.get(0));
        }
    }

    public List<String> getModes() { return modes; }

    public void cycle() {
        int idx = modes.indexOf(getValue());
        if (idx < 0) idx = 0;
        setValue(modes.get((idx + 1) % modes.size()));
    }

    public boolean is(String mode) { return getValue().equalsIgnoreCase(mode); }

    @Override
    public void setValue(String value) {
        for (String m : modes) {
            if (m.equalsIgnoreCase(value)) {
                super.setValue(m);
                return;
            }
        }
    }

    @Override public String serialize() { return getValue(); }
    @Override public void deserialize(String raw) { setValue(raw); }
}
