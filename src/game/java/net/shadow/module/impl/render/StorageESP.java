package net.shadow.module.impl.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityShulkerBox;
import net.shadow.core.ClientCore;
import net.shadow.event.events.Render2DEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class StorageESP extends Module {
    public StorageESP() { super("StorageESP", "List nearby chests and shulker boxes", Category.RENDER); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(Render2DEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.world == null || mc.fontRendererObj == null) return;
            int y = 12;
            for (TileEntity tile : mc.world.loadedTileEntityList) {
                if (!(tile instanceof TileEntityChest) && !(tile instanceof TileEntityShulkerBox)) continue;
                double distance = mc.player.getDistance(tile.getPos().getX() + 0.5,
                        tile.getPos().getY() + 0.5, tile.getPos().getZ() + 0.5);
                if (distance > 64.0) continue;
                mc.fontRendererObj.drawStringWithShadow("Storage " + (int) distance + "m", 6, y, 0xFFFFAA00);
                y += 10;
                if (y > new ScaledResolution(mc).getScaledHeight() / 2) break;
            }
        }, this);
    }
}
