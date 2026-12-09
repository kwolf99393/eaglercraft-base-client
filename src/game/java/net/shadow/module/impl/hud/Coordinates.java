package net.shadow.module.impl.hud;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.Render2DEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class Coordinates extends Module {
    public Coordinates() {
        super("Coordinates", "XYZ coordinates", Category.HUD);
        setEnabled(true);
    }

    @Override
    protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(Render2DEvent.class, e -> {
            if (ClientCore.getInstance().isPanic()) return;
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.fontRendererObj == null) return;
            String s = String.format("XYZ %.1f %.1f %.1f", mc.player.posX, mc.player.posY, mc.player.posZ);
            mc.fontRendererObj.drawStringWithShadow(s, 2, 12, 0xFFFFFF);
        }, this);
    }
}
