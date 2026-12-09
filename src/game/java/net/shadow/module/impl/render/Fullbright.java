package net.shadow.module.impl.render;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class Fullbright extends Module {
    private float prevGamma = 1.0f;
    public Fullbright() { super("Fullbright", "Full brightness", Category.RENDER); }
    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, e -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.gameSettings != null) mc.gameSettings.gammaSetting = 1000.0f;
        }, this);
    }
    @Override protected void onEnable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings != null) { prevGamma = mc.gameSettings.gammaSetting; mc.gameSettings.gammaSetting = 1000.0f; }
    }
    @Override protected void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings != null) mc.gameSettings.gammaSetting = prevGamma;
    }
}
