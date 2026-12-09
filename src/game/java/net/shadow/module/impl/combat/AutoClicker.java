package net.shadow.module.impl.combat;

import net.lax1dude.eaglercraft.Mouse;
import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;

public class AutoClicker extends Module {
    private final NumberSetting cps = new NumberSetting("CPS", 10.0, 1.0, 20.0, 0.5);
    private long lastClick;
    public AutoClicker() { super("AutoClicker", "Clicks at configurable CPS", Category.COMBAT); addSetting(cps); }
    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, e -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.currentScreen != null) return;
            if (!Mouse.isButtonDown(0)) return;
            long now = System.currentTimeMillis();
            if (now - lastClick < 1000.0 / cps.getValue()) return;
            if (mc.player.getCooledAttackStrength(0) < 0.9f) return;
            mc.clickMouse();
            lastClick = now;
        }, this);
    }
}
