package net.shadow.module.impl.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.math.RayTraceResult;
import net.shadow.core.ClientCore;
import net.shadow.event.events.Render2DEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class BlockESP extends Module {
    public BlockESP() { super("BlockESP", "Show information for the targeted block", Category.RENDER); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(Render2DEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.objectMouseOver == null || mc.objectMouseOver.typeOfHit != RayTraceResult.Type.BLOCK
                    || mc.fontRendererObj == null) return;
            net.minecraft.util.math.BlockPos pos = mc.objectMouseOver.getBlockPos();
            String text = mc.world.getBlockState(pos).getBlock().getLocalizedName();
            int y = new ScaledResolution(mc).getScaledHeight() - 28;
            mc.fontRendererObj.drawStringWithShadow(text + " (" + pos.getX() + ", " + pos.getY()
                    + ", " + pos.getZ() + ")", 6, y, 0xFF55FFFF);
        }, this);
    }
}
