package net.shadow.core;

import net.shadow.command.CommandManager;
import net.shadow.config.ConfigManager;
import net.shadow.event.EventBus;
import net.shadow.friend.FriendManager;
import net.shadow.module.ModuleManager;
import net.shadow.util.NotificationManager;

public final class ClientCore {

    public static final String NAME = "Shadow";
    public static final String VERSION = "1.0.0-1.12.2";

    private static ClientCore INSTANCE;

    private final EventBus eventBus = new EventBus();
    private final ModuleManager moduleManager = new ModuleManager();
    private final ConfigManager configManager = new ConfigManager();
    private final CommandManager commandManager = new CommandManager();
    private final FriendManager friendManager = new FriendManager();
    private final NotificationManager notificationManager = new NotificationManager();

    private boolean initialized;
    private boolean panic;

    private ClientCore() {}

    public static ClientCore getInstance() {
        if (INSTANCE == null) INSTANCE = new ClientCore();
        return INSTANCE;
    }

    public void init() {
        if (initialized) return;
        initialized = true;
        moduleManager.init();
        commandManager.init();
        configManager.load();
        notificationManager.notify(NAME + " " + VERSION + " loaded", 3000);
    }

    public void shutdown() {
        if (!initialized) return;
        configManager.save();
        moduleManager.disableAll();
        eventBus.clear();
        initialized = false;
    }

    public EventBus getEventBus() { return eventBus; }
    public ModuleManager getModuleManager() { return moduleManager; }
    public ConfigManager getConfigManager() { return configManager; }
    public CommandManager getCommandManager() { return commandManager; }
    public FriendManager getFriendManager() { return friendManager; }
    public NotificationManager getNotificationManager() { return notificationManager; }
    public boolean isPanic() { return panic; }
    public void setPanic(boolean panic) {
        this.panic = panic;
        if (panic) moduleManager.disableAll();
    }
    public void togglePanic() { setPanic(!panic); }
}
