package net.shadow.module.impl.world;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.BooleanSetting;
import net.shadow.module.settings.ModeSetting;
import net.shadow.module.settings.NumberSetting;

/**
 * Simple mine bot: toggle on, set radius, it breaks nearby blocks.
 * No pathfinding — stands still and mines in a sphere/box around you.
 */
public class Nuker extends Module {
    private final NumberSetting radius = new NumberSetting("Radius", 3.0, 1.0, 5.0, 1.0);
    private final ModeSetting shape = new ModeSetting("Shape", "Sphere", "Sphere", "Cube");
    private final ModeSetting filter = new ModeSetting("Filter", "All", "All", "Ores", "Flatten");
    private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
    private final BooleanSetting swing = new BooleanSetting("Swing", true);

    private BlockPos target;

    public Nuker() {
        super("Nuker", "Auto-mine blocks in a radius", Category.WORLD);
        addSetting(radius);
        addSetting(shape);
        addSetting(filter);
        addSetting(rotate);
        addSetting(swing);
    }

    @Override
    protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, e -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.world == null || mc.currentScreen != null) {
                target = null;
                return;
            }

            if (target == null || !isValid(mc, target)) {
                target = findNext(mc);
            }
            if (target == null) return;

            if (rotate.isEnabled()) {
                faceBlock(mc, target);
            }

            EnumFacing face = EnumFacing.UP;
            if (mc.playerController.getIsHittingBlock()) {
                mc.playerController.onPlayerDamageBlock(target, face);
            } else {
                mc.playerController.clickBlock(target, face);
            }
            if (swing.isEnabled()) {
                mc.player.swingArm(EnumHand.MAIN_HAND);
            }
        }, this);
    }

    private BlockPos findNext(Minecraft mc) {
        int r = radius.getInt();
        BlockPos center = new BlockPos(mc.player.posX, mc.player.posY, mc.player.posZ);
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;

        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    if (shape.is("Sphere") && x * x + y * y + z * z > r * r) continue;

                    BlockPos pos = center.add(x, y, z);
                    if (!isValid(mc, pos)) continue;

                    double d = mc.player.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                    if (d < nearest) {
                        nearest = d;
                        best = pos;
                    }
                }
            }
        }
        return best;
    }

    private boolean isValid(Minecraft mc, BlockPos pos) {
        if (pos == null || mc.world.isAirBlock(pos)) return false;

        IBlockState state = mc.world.getBlockState(pos);
        Block block = state.getBlock();
        if (block == Blocks.BEDROCK || block == Blocks.BARRIER || block == Blocks.AIR) return false;

        // Don't mine the block you're standing in
        BlockPos feet = new BlockPos(mc.player.posX, mc.player.posY, mc.player.posZ);
        BlockPos head = feet.up();
        if (pos.equals(feet) || pos.equals(head)) return false;

        String f = filter.getValue();
        if ("Flatten".equals(f)) {
            // Only same Y as feet (clear a floor layer)
            if (pos.getY() != feet.getY()) return false;
        } else if ("Ores".equals(f)) {
            if (!isOre(block)) return false;
        }

        // Must be within reach roughly
        double d = mc.player.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        double max = (radius.getValue() + 1.5) * (radius.getValue() + 1.5);
        return d <= max;
    }

    private static boolean isOre(Block block) {
        return block == Blocks.COAL_ORE
                || block == Blocks.IRON_ORE
                || block == Blocks.GOLD_ORE
                || block == Blocks.DIAMOND_ORE
                || block == Blocks.EMERALD_ORE
                || block == Blocks.LAPIS_ORE
                || block == Blocks.REDSTONE_ORE
                || block == Blocks.LIT_REDSTONE_ORE
                || block == Blocks.QUARTZ_ORE;
    }

    private static void faceBlock(Minecraft mc, BlockPos pos) {
        double dx = pos.getX() + 0.5 - mc.player.posX;
        double dy = pos.getY() + 0.5 - (mc.player.posY + mc.player.getEyeHeight());
        double dz = pos.getZ() + 0.5 - mc.player.posZ;
        double horiz = MathHelper.sqrt(dx * dx + dz * dz);
        mc.player.rotationYaw = (float) (MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
        mc.player.rotationPitch = (float) (-(MathHelper.atan2(dy, horiz) * 180.0 / Math.PI));
    }

    @Override
    protected void onDisable() {
        target = null;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.playerController != null) {
            mc.playerController.resetBlockRemoving();
        }
    }
}
