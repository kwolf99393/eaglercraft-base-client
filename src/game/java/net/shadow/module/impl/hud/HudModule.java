package net.shadow.module.impl.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.shadow.core.ClientCore;
import net.shadow.event.events.Render2DEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;

public abstract class HudModule extends Module {
    private final NumberSetting posX, posY;

    protected HudModule(String name, String desc, int x, int y) {
        super(name, desc, Category.HUD);
        posX = new NumberSetting("X", x, -1, 4000, 1);
        posY = new NumberSetting("Y", y, 0, 4000, 1);
        addSetting(posX);
        addSetting(posY);
    }

    public abstract int width(Minecraft mc);
    public abstract int height(Minecraft mc);
    public abstract void draw(Minecraft mc, int x, int y);

    // X of -1 means "stick to the right edge"
    public int x(Minecraft mc) {
        int sw = new ScaledResolution(mc).getScaledWidth();
        int max = Math.max(0, sw - width(mc) - 2);
        return posX.getInt() < 0 ? max : Math.min(posX.getInt(), max);
    }

    public int y(Minecraft mc) {
        int sh = new ScaledResolution(mc).getScaledHeight();
        return Math.min(posY.getInt(), Math.max(0, sh - height(mc)));
    }

    public void moveTo(int x, int y) {
        posX.setValue((double) Math.max(0, x));
        posY.setValue((double) Math.max(0, y));
    }

    @Override
    protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(Render2DEvent.class, e -> {
            if (ClientCore.getInstance().isPanic()) return;
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.fontRendererObj == null) return;
            mc.entityRenderer.setupOverlayRendering();
            draw(mc, x(mc), y(mc));
        }, this);
    }
}
