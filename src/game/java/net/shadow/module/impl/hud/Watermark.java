package net.shadow.module.impl.hud;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.Render2DEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.ColorSetting;

public class Watermark extends Module {
    private final ColorSetting color = new ColorSetting("Color", 0xFF55FFFF);

    public Watermark() {
        super("Watermark", "Client watermark", Category.HUD);
        addSetting(color);
        setEnabled(true);
    }

    @Override
    protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(Render2DEvent.class, e -> {
            if (ClientCore.getInstance().isPanic()) return;
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.fontRendererObj == null) return;
            mc.fontRendererObj.drawStringWithShadow(ClientCore.NAME + " " + ClientCore.VERSION, 2, 2, color.getValue());
        }, this);
    }
}
