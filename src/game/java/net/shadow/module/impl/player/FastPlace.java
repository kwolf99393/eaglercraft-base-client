package net.shadow.module.impl.player;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;

public class FastPlace extends Module {
    private final NumberSetting delay = new NumberSetting("Delay", 0.0, 0.0, 4.0, 1.0);

    public FastPlace() {
        super("FastPlace", "Reduce right-click placement delay", Category.PLAYER);
        addSetting(delay);
    }

    public int getDelay() { return delay.getInt(); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.gameSettings != null && mc.gameSettings.keyBindUseItem.isKeyDown()) {
                mc.setRightClickDelay(getDelay());
            }
        }, this);
    }
}
