package net.shadow.command;

import net.minecraft.client.Minecraft;
import net.lax1dude.eaglercraft.KeyboardConstants;
import net.minecraft.util.text.TextComponentString;
import net.shadow.core.ClientCore;
import net.shadow.module.Module;
import net.shadow.module.settings.BooleanSetting;
import net.shadow.module.settings.ColorSetting;
import net.shadow.module.settings.KeybindSetting;
import net.shadow.module.settings.ModeSetting;
import net.shadow.module.settings.NumberSetting;
import net.shadow.module.settings.Setting;

import java.util.Locale;

public final class CommandManager {
    public void init() {}

    public boolean handle(String message) {
        if (message == null || !message.startsWith(".")) return false;
        String body = message.substring(1).trim();
        if (body.isEmpty()) return true;
        String[] parts = body.split("\\s+");
        String cmd = parts[0].toLowerCase(Locale.ROOT);
        String[] args = new String[parts.length - 1];
        System.arraycopy(parts, 1, args, 0, args.length);
        try {
            switch (cmd) {
                case "help":
                    chat(".help .toggle <module> .<module> .bind <module> <key|none>");
                    chat(".set <module> <setting> <value> .modules .panic .unpanic .friend .config");
                    break;
                case "toggle":
                case "t":
                    if (args.length < 1) { chat("Usage: .toggle <module>"); break; }
                    ModuleMatch toggleMatch = findModule(args, 0, args.length);
                    Module m = toggleMatch.module;
                    if (m == null || toggleMatch.consumed != args.length) {
                        chat("Unknown module: " + join(args, 0, args.length));
                        break;
                    }
                    m.toggle();
                    chat(m.getName() + " " + (m.isEnabled() ? "enabled" : "disabled"));
                    break;
                case "bind":
                    bind(args);
                    break;
                case "set":
                    set(args);
                    break;
                case "modules":
                case "mods":
                    for (Module mod : ClientCore.getInstance().getModuleManager().getModules()) {
                        chat((mod.isEnabled() ? "[ON] " : "[OFF] ") + mod.getName());
                    }
                    break;
                case "panic":
                    ClientCore.getInstance().setPanic(true);
                    chat("Panic enabled");
                    break;
                case "unpanic":
                    ClientCore.getInstance().setPanic(false);
                    chat("Panic disabled");
                    break;
                case "friend":
                    if (args.length < 1) { chat("Usage: .friend add|remove|list <name>"); break; }
                    String sub = args[0].toLowerCase(Locale.ROOT);
                    if (sub.equals("list")) {
                        for (String n : ClientCore.getInstance().getFriendManager().getFriends()) chat(n);
                    } else if (args.length >= 2) {
                        if (sub.equals("add")) {
                            ClientCore.getInstance().getFriendManager().add(args[1]);
                            chat("Added " + args[1]);
                        } else if (sub.equals("remove")) {
                            ClientCore.getInstance().getFriendManager().remove(args[1]);
                            chat("Removed " + args[1]);
                        }
                    }
                    break;
                case "config":
                    if (args.length < 1) { chat("Usage: .config save|load|list [name]"); break; }
                    if (args[0].equalsIgnoreCase("save"))
                        ClientCore.getInstance().getConfigManager().save(args.length > 1 ? args[1] : "default");
                    else if (args[0].equalsIgnoreCase("load"))
                        ClientCore.getInstance().getConfigManager().load(args.length > 1 ? args[1] : "default");
                    else if (args[0].equalsIgnoreCase("list"))
                        for (String c : ClientCore.getInstance().getConfigManager().list()) chat(c);
                    break;
                default:
                    Module directModule = findModule(parts, 0, 1).module;
                    if (directModule == null) {
                        chat("Unknown command or module: " + cmd + ". Use .help");
                    } else {
                        toggleModule(directModule, args);
                    }
                    break;
            }
        } catch (Exception e) {
            chat("Error: " + e.getMessage());
        }
        return true;
    }

    private void bind(String[] args) {
        ModuleMatch match = findModule(args, 0, args.length);
        if (match.module == null || match.consumed >= args.length) {
            chat("Usage: .bind <module> <key|none>");
            return;
        }

        String key = args[match.consumed];
        int keyCode;
        if (key.equalsIgnoreCase("none") || key.equalsIgnoreCase("off")) {
            keyCode = 0;
        } else {
            keyCode = parseKey(key);
            if (keyCode < 0) {
                chat("Unknown key: " + key);
                return;
            }
        }
        match.module.getKeybind().setKey(keyCode);
        chat(match.module.getName() + " bound to "
                + (keyCode == 0 ? "none" : KeyboardConstants.getKeyName(keyCode)));
    }

    private void set(String[] args) {
        ModuleMatch match = findModule(args, 0, args.length);
        if (match.module == null || args.length < match.consumed + 2) {
            chat("Usage: .set <module> <setting> <value>");
            return;
        }

        String settingName = args[match.consumed];
        Setting<?> setting = match.module.getSetting(settingName);
        if (setting == null) {
            chat("Unknown setting: " + settingName);
            return;
        }
        String value = join(args, match.consumed + 1, args.length);
        if (!setSetting(setting, value)) {
            chat("Invalid value for " + settingName + ": " + value);
            return;
        }
        chat(match.module.getName() + " " + setting.getName() + " = " + setting.serialize());
    }

    private boolean setSetting(Setting<?> setting, String value) {
        if (setting instanceof BooleanSetting) {
            if (!value.equalsIgnoreCase("true") && !value.equalsIgnoreCase("false")) return false;
        } else if (setting instanceof ModeSetting) {
            boolean valid = false;
            for (String mode : ((ModeSetting) setting).getModes()) {
                if (mode.equalsIgnoreCase(value)) {
                    valid = true;
                    break;
                }
            }
            if (!valid) return false;
        } else if (setting instanceof NumberSetting) {
            try {
                double number = Double.parseDouble(value);
                if (Double.isNaN(number) || Double.isInfinite(number)) return false;
            } catch (NumberFormatException e) {
                return false;
            }
        } else if (setting instanceof KeybindSetting) {
            int keyCode = parseKey(value);
            if (keyCode < 0) return false;
            ((KeybindSetting) setting).setKey(keyCode);
            return true;
        } else if (setting instanceof ColorSetting) {
            String color = value.startsWith("0x") || value.startsWith("0X") ? value.substring(2) : value;
            try {
                Long.parseLong(color, 16);
            } catch (NumberFormatException e) {
                return false;
            }
        }
        setting.deserialize(value);
        return true;
    }

    private void toggleModule(Module module, String[] args) {
        if (args.length > 1 || (args.length == 1 && !isToggleAction(args[0]))) {
            chat("Usage: ." + module.getName().toLowerCase(Locale.ROOT) + " [on|off|toggle]");
            return;
        }
        if (args.length == 0 || args[0].equalsIgnoreCase("toggle")) {
            module.toggle();
        } else {
            module.setEnabled(args[0].equalsIgnoreCase("on"));
        }
        chat(module.getName() + " " + (module.isEnabled() ? "enabled" : "disabled"));
    }

    private boolean isToggleAction(String action) {
        return action.equalsIgnoreCase("on") || action.equalsIgnoreCase("off")
                || action.equalsIgnoreCase("toggle");
    }

    private int parseKey(String key) {
        try {
            int keyCode = Integer.parseInt(key);
            return keyCode > 0 && keyCode < 256 ? keyCode : -1;
        } catch (NumberFormatException e) {
            for (int keyCode = 1; keyCode < 256; keyCode++) {
                if (KeyboardConstants.getKeyName(keyCode).equalsIgnoreCase(key)) return keyCode;
            }
            return -1;
        }
    }

    private ModuleMatch findModule(String[] words, int start, int end) {
        Module result = null;
        int consumed = 0;
        StringBuilder candidate = new StringBuilder();
        for (int i = start; i < end; i++) {
            if (candidate.length() > 0) candidate.append(' ');
            candidate.append(words[i]);
            String normalizedCandidate = normalize(candidate.toString());
            for (Module module : ClientCore.getInstance().getModuleManager().getModules()) {
                if (normalize(module.getName()).equals(normalizedCandidate)) {
                    result = module;
                    consumed = i - start + 1;
                    break;
                }
            }
        }
        return new ModuleMatch(result, consumed);
    }

    private String normalize(String value) {
        return value.replaceAll("[^A-Za-z0-9]", "").toLowerCase(Locale.ROOT);
    }

    private String join(String[] words, int start, int end) {
        StringBuilder result = new StringBuilder();
        for (int i = start; i < end; i++) {
            if (result.length() > 0) result.append(' ');
            result.append(words[i]);
        }
        return result.toString();
    }

    private static final class ModuleMatch {
        final Module module;
        final int consumed;

        ModuleMatch(Module module, int consumed) {
            this.module = module;
            this.consumed = consumed;
        }
    }

    private void chat(String msg) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.ingameGUI != null) {
            mc.ingameGUI.getChatGUI().printChatMessage(new TextComponentString("\u00a7b[Shadow]\u00a7r " + msg));
        }
    }
}
