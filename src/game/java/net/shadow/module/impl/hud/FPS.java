package net.shadow.module.impl.hud;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.Render2DEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class FPS extends Module {
    public FPS() {
        super("FPS", "FPS counter", Category.HUD);
        setEnabled(true);
    }

    @Override
    protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(Render2DEvent.class, e -> {
            if (ClientCore.getInstance().isPanic()) return;
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.fontRendererObj == null) return;
            mc.fontRendererObj.drawStringWithShadow("FPS: " + Minecraft.getDebugFPS(), 2, 22, 0xFFFFFF);
        }, this);
    }
}
