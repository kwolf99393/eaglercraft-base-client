package net.shadow.command;

import net.minecraft.client.Minecraft;
import net.minecraft.util.text.TextComponentString;
import net.shadow.core.ClientCore;
import net.shadow.module.Module;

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
                    chat(".help .toggle .modules .panic .unpanic .friend .config");
                    break;
                case "toggle":
                case "t":
                    if (args.length < 1) { chat("Usage: .toggle <module>"); break; }
                    Module m = ClientCore.getInstance().getModuleManager().getModule(args[0]);
                    if (m == null) { chat("Unknown module: " + args[0]); break; }
                    m.toggle();
                    chat(m.getName() + " " + (m.isEnabled() ? "enabled" : "disabled"));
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
                    chat("Unknown command. .help");
                    break;
            }
        } catch (Exception e) {
            chat("Error: " + e.getMessage());
        }
        return true;
    }

    private void chat(String msg) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.ingameGUI != null) {
            mc.ingameGUI.getChatGUI().printChatMessage(new TextComponentString("\u00a7b[Shadow]\u00a7r " + msg));
        }
    }
}
