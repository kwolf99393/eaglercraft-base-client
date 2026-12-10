package net.shadow.module.impl.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.shadow.core.ClientCore;
import net.shadow.event.events.Render2DEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;

public class Radar extends Module {
    private final NumberSetting range = new NumberSetting("Range", 48.0, 8.0, 128.0, 4.0);
    private final NumberSetting size = new NumberSetting("Size", 100.0, 60.0, 160.0, 5.0);

    public Radar() {
        super("Radar", "Minimap radar", Category.HUD);
        addSetting(range);
        addSetting(size);
    }

    @Override
    protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(Render2DEvent.class, event -> {
            if (ClientCore.getInstance().isPanic()) return;
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.world == null) return;

            int diameter = size.getInt();
            int radius = diameter / 2;
            int centerX = 8 + radius;
            int centerY = 8 + radius;
            Gui.drawRect(8, 8, 8 + diameter, 8 + diameter, 0x90000000);
            Gui.drawRect(centerX - 1, centerY - 1, centerX + 2, centerY + 2, 0xFFFFFFFF);

            double yaw = Math.toRadians(mc.player.rotationYaw);
            double maxDistance = range.getValue();
            for (Entity entity : mc.world.loadedEntityList) {
                if (!(entity instanceof EntityPlayer) || entity == mc.player || entity.isDead) continue;
                EntityPlayer player = (EntityPlayer) entity;
                if (ClientCore.getInstance().getFriendManager().isFriend(player.getName())) continue;

                double dx = player.posX - mc.player.posX;
                double dz = player.posZ - mc.player.posZ;
                double distance = Math.sqrt(dx * dx + dz * dz);
                if (distance > maxDistance) continue;
                double rotatedX = dx * Math.cos(yaw) - dz * Math.sin(yaw);
                double rotatedZ = dx * Math.sin(yaw) + dz * Math.cos(yaw);
                int dotX = centerX + (int) Math.floor(rotatedX / maxDistance * (radius - 5));
                int dotY = centerY + (int) Math.floor(rotatedZ / maxDistance * (radius - 5));
                Gui.drawRect(dotX - 1, dotY - 1, dotX + 2, dotY + 2, 0xFFFF5555);
            }
        }, this);
    }
}
