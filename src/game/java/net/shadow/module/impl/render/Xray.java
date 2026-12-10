package net.shadow.module.impl.render;

import net.minecraft.client.Minecraft;
import net.minecraft.block.Block;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.shadow.core.ClientCore;
import net.shadow.event.events.Render2DEvent;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class Xray extends Module {
    private static volatile boolean filteringEnabled;
    private String nearbyOres = "No ores nearby";

    public Xray() { super("Xray", "Locate nearby ore blocks", Category.RENDER); }

    public static boolean isFilteringEnabled() { return filteringEnabled; }

    public static boolean isOre(Block block) {
        return block == Blocks.DIAMOND_ORE || block == Blocks.EMERALD_ORE || block == Blocks.GOLD_ORE
                || block == Blocks.IRON_ORE || block == Blocks.LAPIS_ORE || block == Blocks.REDSTONE_ORE
                || block == Blocks.COAL_ORE;
    }

    @Override protected void onEnable() {
        filteringEnabled = true;
        reloadChunks();
    }

    @Override protected void onDisable() {
        filteringEnabled = false;
        reloadChunks();
    }

    private void reloadChunks() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.renderGlobal != null) mc.renderGlobal.loadRenderers();
    }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.world == null || mc.player.ticksExisted % 10 != 0) return;
            BlockPos center = new BlockPos(mc.player);
            int found = 0;
            StringBuilder result = new StringBuilder();
            for (int x = -8; x <= 8 && found < 5; x++) {
                for (int y = -6; y <= 6 && found < 5; y++) {
                    for (int z = -8; z <= 8 && found < 5; z++) {
                        BlockPos pos = center.add(x, y, z);
                        net.minecraft.block.Block block = mc.world.getBlockState(pos).getBlock();
                        if (isOre(block)) {
                            if (found++ > 0) result.append(", ");
                            result.append(block.getLocalizedName()).append(" ").append((int) mc.player.getDistance(
                                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)).append("m");
                        }
                    }
                }
            }
            nearbyOres = found == 0 ? "No ores nearby" : result.toString();
        }, this);
        ClientCore.getInstance().getEventBus().register(Render2DEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.fontRendererObj != null) mc.fontRendererObj.drawStringWithShadow(nearbyOres, 6,
                    new ScaledResolution(mc).getScaledHeight() - 16, 0xFF55FFFF);
        }, this);
    }
}
