package net.shadow.module.impl.render;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class NoWeather extends Module {
    private float oldRain;
    private float oldThunder;

    public NoWeather() { super("NoWeather", "Hide rain and thunder", Category.RENDER); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.world == null) return;
            oldRain = mc.world.getRainStrength(1.0F);
            oldThunder = mc.world.getThunderStrength(1.0F);
            mc.world.setRainStrength(0.0F);
            mc.world.setThunderStrength(0.0F);
        }, this);
    }

    @Override protected void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world != null) {
            mc.world.setRainStrength(oldRain);
            mc.world.setThunderStrength(oldThunder);
        }
    }
}
