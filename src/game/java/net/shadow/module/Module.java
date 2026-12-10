package net.shadow.module;

import net.shadow.core.ClientCore;
import net.shadow.module.settings.KeybindSetting;
import net.shadow.module.settings.Setting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Module {
    private final String name;
    private final String description;
    private final Category category;
    private final KeybindSetting keybind;
    private boolean enabled;
    private final List<Setting<?>> settings = new ArrayList<>();

    protected Module(String name, String description, Category category) {
        this(name, description, category, 0);
    }

    protected Module(String name, String description, Category category, int defaultKey) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.keybind = new KeybindSetting("Keybind", "Toggle key", defaultKey);
        this.settings.add(keybind);
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public boolean isEnabled() { return enabled; }
    public KeybindSetting getKeybind() { return keybind; }
    public int getKey() { return keybind.getKey(); }
    public List<Setting<?>> getSettings() { return Collections.unmodifiableList(settings); }

    protected void addSetting(Setting<?> setting) { settings.add(setting); }

    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) { onEnable(); registerListeners(); }
        else { unregisterListeners(); onDisable(); }
        Module registered = ClientCore.getInstance().getModuleManager().getModule(name);
        if (registered == this) {
            ClientCore.getInstance().getNotificationManager().notify(
                    name + (enabled ? " enabled" : " disabled"), 2000);
        }
    }

    public void toggle() { setEnabled(!enabled); }
    protected void onEnable() {}
    protected void onDisable() {}
    protected void registerListeners() {}
    protected void unregisterListeners() {
        ClientCore.getInstance().getEventBus().unregister(this);
    }

    public Setting<?> getSetting(String name) {
        for (Setting<?> s : settings) if (s.getName().equalsIgnoreCase(name)) return s;
        return null;
    }
}
