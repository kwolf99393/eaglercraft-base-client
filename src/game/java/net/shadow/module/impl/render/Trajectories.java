package net.shadow.module.impl.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.init.Items;
import net.shadow.core.ClientCore;
import net.shadow.event.events.Render2DEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class Trajectories extends Module {
    public Trajectories() { super("Trajectories", "Show a projected throw arc while holding a projectile", Category.RENDER); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(Render2DEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.player.getHeldItemMainhand().getItem() != Items.ENDER_PEARL
                    && mc.player.getHeldItemMainhand().getItem() != Items.SNOWBALL
                    && mc.player.getHeldItemMainhand().getItem() != Items.EGG
                    || mc.player.isHandActive()) return;
            int centerX = new ScaledResolution(mc).getScaledWidth() / 2;
            int centerY = new ScaledResolution(mc).getScaledHeight() / 2;
            for (int i = 0; i < 12; i++) {
                double time = i * 0.45;
                double pitch = Math.toRadians(mc.player.rotationPitch);
                int x = centerX + i * 3;
                int y = centerY + (int) (Math.sin(pitch) * time * 10.0 + time * time * 1.8);
                Gui.drawRect(x, y, x + 2, y + 2, 0xFF55FFFF);
            }
        }, this);
    }
}
