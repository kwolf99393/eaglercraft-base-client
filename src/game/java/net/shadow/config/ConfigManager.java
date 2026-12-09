package net.shadow.config;

import net.lax1dude.eaglercraft.internal.vfs2.VFile2;
import net.shadow.core.ClientCore;
import net.shadow.module.Module;
import net.shadow.module.settings.Setting;

import java.util.ArrayList;
import java.util.List;

public final class ConfigManager {
    private static final String DIR = "shadow/configs";

    public void load() { load("default"); }
    public void save() { save("default"); }

    public void save(String name) {
        try {
            VFile2 dir = new VFile2(DIR);
            if (!dir.exists()) dir.mkdirs();
            StringBuilder sb = new StringBuilder();
            for (Module m : ClientCore.getInstance().getModuleManager().getModules()) {
                sb.append("mod:").append(m.getName()).append("=").append(m.isEnabled()).append('\n');
                for (Setting<?> s : m.getSettings()) {
                    sb.append("set:").append(m.getName()).append('.').append(s.getName()).append('=').append(s.serialize()).append('\n');
                }
            }
            VFile2 f = new VFile2(DIR + "/" + name + ".cfg");
            f.setAllChars(sb.toString());
        } catch (Throwable t) {
            // ignore storage failures in browser
        }
    }

    public void load(String name) {
        try {
            VFile2 f = new VFile2(DIR + "/" + name + ".cfg");
            if (!f.exists()) return;
            String data = f.getAllChars();
            if (data == null) return;
            for (String line : data.split("\n")) {
                line = line.trim();
                if (line.startsWith("mod:")) {
                    int eq = line.indexOf('=');
                    if (eq < 0) continue;
                    String modName = line.substring(4, eq);
                    boolean on = Boolean.parseBoolean(line.substring(eq + 1));
                    Module m = ClientCore.getInstance().getModuleManager().getModule(modName);
                    if (m != null) m.setEnabled(on);
                } else if (line.startsWith("set:")) {
                    int eq = line.indexOf('=');
                    if (eq < 0) continue;
                    String key = line.substring(4, eq);
                    String val = line.substring(eq + 1);
                    int dot = key.indexOf('.');
                    if (dot < 0) continue;
                    Module m = ClientCore.getInstance().getModuleManager().getModule(key.substring(0, dot));
                    if (m == null) continue;
                    Setting<?> s = m.getSetting(key.substring(dot + 1));
                    if (s != null) s.deserialize(val);
                }
            }
        } catch (Throwable t) {
            // ignore
        }
    }

    public List<String> list() {
        List<String> out = new ArrayList<>();
        try {
            VFile2 dir = new VFile2(DIR);
            if (!dir.exists()) return out;
            String[] kids = dir.list();
            if (kids == null) return out;
            for (String k : kids) {
                if (k.endsWith(".cfg")) out.add(k.substring(0, k.length() - 4));
            }
        } catch (Throwable ignored) {}
        return out;
    }
}
