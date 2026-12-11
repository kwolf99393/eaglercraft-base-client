package net.shadow.module.impl.world;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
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
import net.shadow.module.settings.NumberSetting;

/**
 * Finds ores, walks toward them, and digs through blocking blocks (down / sideways).
 */
public class OreMiner extends Module {
    private final NumberSetting scanRange = new NumberSetting("ScanRange", 16.0, 4.0, 32.0, 1.0);
    private final NumberSetting mineRange = new NumberSetting("MineRange", 4.0, 2.5, 6.0, 0.1);
    private final BooleanSetting coal = new BooleanSetting("Coal", true);
    private final BooleanSetting iron = new BooleanSetting("Iron", true);
    private final BooleanSetting gold = new BooleanSetting("Gold", true);
    private final BooleanSetting diamond = new BooleanSetting("Diamond", true);
    private final BooleanSetting emerald = new BooleanSetting("Emerald", true);
    private final BooleanSetting lapis = new BooleanSetting("Lapis", true);
    private final BooleanSetting redstone = new BooleanSetting("Redstone", true);
    private final BooleanSetting quartz = new BooleanSetting("Quartz", true);
    private final BooleanSetting dig = new BooleanSetting("Dig", true);
    private final BooleanSetting sprint = new BooleanSetting("Sprint", true);

    private BlockPos oreTarget;
    private BlockPos digTarget;
    private boolean holdingForward;

    public OreMiner() {
        super("OreMiner", "Walk/dig to ores and mine them", Category.WORLD);
        addSetting(scanRange);
        addSetting(mineRange);
        addSetting(coal);
        addSetting(iron);
        addSetting(gold);
        addSetting(diamond);
        addSetting(emerald);
        addSetting(lapis);
        addSetting(redstone);
        addSetting(quartz);
        addSetting(dig);
        addSetting(sprint);
    }

    @Override
    protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, this::onTick, this);
    }

    private void onTick(TickEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null || mc.currentScreen != null) {
            releaseForward(mc);
            oreTarget = null;
            digTarget = null;
            return;
        }

        if (oreTarget == null || !isWantedOre(mc, oreTarget)) {
            oreTarget = findOre(mc);
            digTarget = null;
        }
        if (oreTarget == null) {
            releaseForward(mc);
            digTarget = null;
            return;
        }

        double distSq = mc.player.getDistanceSq(
                oreTarget.getX() + 0.5, oreTarget.getY() + 0.5, oreTarget.getZ() + 0.5);
        double mine = mineRange.getValue();

        // Close enough to the ore — mine it
        if (distSq <= mine * mine) {
            releaseForward(mc);
            digTarget = null;
            faceBlock(mc, oreTarget);
            breakBlock(mc, oreTarget);
            return;
        }

        // Need to dig through something first?
        if (dig.isEnabled()) {
            if (digTarget == null || !isBreakable(mc, digTarget)) {
                digTarget = nextBlockToward(mc, oreTarget);
            }
            if (digTarget != null) {
                releaseForward(mc);
                faceBlock(mc, digTarget);
                breakBlock(mc, digTarget);
                return;
            }
        }

        // Path is clear enough — walk
        faceBlock(mc, oreTarget);
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), true);
        holdingForward = true;
        if (sprint.isEnabled()
                && !mc.player.isSneaking()
                && mc.player.getFoodStats().getFoodLevel() > 6) {
            mc.player.setSprinting(true);
        }
        if (mc.player.onGround && mc.player.isCollidedHorizontally) {
            mc.player.jump();
        }
    }

    /**
     * Pick the next solid block between the player and the ore (for tunneling).
     * Prefers: head-level in front, feet-level in front, then down if ore is below, then up.
     */
    private BlockPos nextBlockToward(Minecraft mc, BlockPos ore) {
        double px = mc.player.posX;
        double py = mc.player.posY + mc.player.getEyeHeight();
        double pz = mc.player.posZ;

        double dx = (ore.getX() + 0.5) - px;
        double dy = (ore.getY() + 0.5) - py;
        double dz = (ore.getZ() + 0.5) - pz;
        double len = MathHelper.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 0.1) return null;

        dx /= len;
        dy /= len;
        dz /= len;

        // Step along the line from eyes toward ore, find first solid breakable block in reach
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        float reach = 4.5f;

        for (float t = 0.5f; t <= reach + 0.5f; t += 0.5f) {
            int bx = MathHelper.floor(px + dx * t);
            int by = MathHelper.floor(py + dy * t);
            int bz = MathHelper.floor(pz + dz * t);
            BlockPos pos = new BlockPos(bx, by, bz);

            // Never dig the block we're standing in
            BlockPos feet = new BlockPos(mc.player.posX, mc.player.posY, mc.player.posZ);
            if (pos.equals(feet) || pos.equals(feet.up())) continue;

            if (!isBreakable(mc, pos)) continue;

            // Don't dig the ore itself here — handled separately when in mineRange
            if (pos.equals(ore)) continue;

            double d = mc.player.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
            if (d < bestDist && d <= reach * reach) {
                bestDist = d;
                best = pos;
            }
        }

        // Also check the block directly under feet if ore is clearly below (dig down)
        if (ore.getY() < mc.player.posY - 0.5) {
            BlockPos below = new BlockPos(mc.player.posX, mc.player.posY - 1, mc.player.posZ);
            if (isBreakable(mc, below)) {
                double d = mc.player.getDistanceSq(below.getX() + 0.5, below.getY() + 0.5, below.getZ() + 0.5);
                if (d < bestDist) best = below;
            }
        }

        // Block right in front at feet / head if walking into a wall
        EnumFacing facing = mc.player.getHorizontalFacing();
        BlockPos frontFeet = new BlockPos(mc.player.posX, mc.player.posY, mc.player.posZ).offset(facing);
        BlockPos frontHead = frontFeet.up();
        if (isBreakable(mc, frontHead)) {
            double d = mc.player.getDistanceSq(frontHead.getX() + 0.5, frontHead.getY() + 0.5, frontHead.getZ() + 0.5);
            if (d < bestDist) best = frontHead;
        }
        if (isBreakable(mc, frontFeet)) {
            double d = mc.player.getDistanceSq(frontFeet.getX() + 0.5, frontFeet.getY() + 0.5, frontFeet.getZ() + 0.5);
            if (d < bestDist) best = frontFeet;
        }

        return best;
    }

    private void breakBlock(Minecraft mc, BlockPos pos) {
        EnumFacing face = closestFace(mc, pos);
        if (mc.playerController.getIsHittingBlock()) {
            mc.playerController.onPlayerDamageBlock(pos, face);
        } else {
            mc.playerController.clickBlock(pos, face);
        }
        mc.player.swingArm(EnumHand.MAIN_HAND);
    }

    private boolean isBreakable(Minecraft mc, BlockPos pos) {
        if (pos == null || mc.world.isAirBlock(pos)) return false;
        IBlockState state = mc.world.getBlockState(pos);
        Block block = state.getBlock();
        if (block == Blocks.AIR || block == Blocks.BEDROCK || block == Blocks.BARRIER) return false;
        if (block == Blocks.LAVA || block == Blocks.FLOWING_LAVA) return false;
        if (block == Blocks.WATER || block == Blocks.FLOWING_WATER) return false;
        return true;
    }

    private BlockPos findOre(Minecraft mc) {
        int r = scanRange.getInt();
        BlockPos center = new BlockPos(mc.player.posX, mc.player.posY, mc.player.posZ);
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;

        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    if (x * x + y * y + z * z > r * r) continue;
                    BlockPos pos = center.add(x, y, z);
                    if (!isWantedOre(mc, pos)) continue;
                    double d = mc.player.getDistanceSq(
                            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                    if (d < nearest) {
                        nearest = d;
                        best = pos;
                    }
                }
            }
        }
        return best;
    }

    private boolean isWantedOre(Minecraft mc, BlockPos pos) {
        if (pos == null || mc.world.isAirBlock(pos)) return false;
        Block block = mc.world.getBlockState(pos).getBlock();
        if (coal.isEnabled() && block == Blocks.COAL_ORE) return true;
        if (iron.isEnabled() && block == Blocks.IRON_ORE) return true;
        if (gold.isEnabled() && block == Blocks.GOLD_ORE) return true;
        if (diamond.isEnabled() && block == Blocks.DIAMOND_ORE) return true;
        if (emerald.isEnabled() && block == Blocks.EMERALD_ORE) return true;
        if (lapis.isEnabled() && block == Blocks.LAPIS_ORE) return true;
        if (redstone.isEnabled() && (block == Blocks.REDSTONE_ORE || block == Blocks.LIT_REDSTONE_ORE)) return true;
        if (quartz.isEnabled() && block == Blocks.QUARTZ_ORE) return true;
        return false;
    }

    private static void faceBlock(Minecraft mc, BlockPos pos) {
        double dx = pos.getX() + 0.5 - mc.player.posX;
        double dy = pos.getY() + 0.5 - (mc.player.posY + mc.player.getEyeHeight());
        double dz = pos.getZ() + 0.5 - mc.player.posZ;
        double horiz = MathHelper.sqrt(dx * dx + dz * dz);
        mc.player.rotationYaw = (float) (MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
        mc.player.rotationPitch = (float) (-(MathHelper.atan2(dy, horiz) * 180.0 / Math.PI));
    }

    private static EnumFacing closestFace(Minecraft mc, BlockPos pos) {
        double dx = mc.player.posX - (pos.getX() + 0.5);
        double dy = (mc.player.posY + mc.player.getEyeHeight()) - (pos.getY() + 0.5);
        double dz = mc.player.posZ - (pos.getZ() + 0.5);
        double ax = Math.abs(dx), ay = Math.abs(dy), az = Math.abs(dz);
        if (ay >= ax && ay >= az) return dy > 0 ? EnumFacing.UP : EnumFacing.DOWN;
        if (ax >= az) return dx > 0 ? EnumFacing.EAST : EnumFacing.WEST;
        return dz > 0 ? EnumFacing.SOUTH : EnumFacing.NORTH;
    }

    private void releaseForward(Minecraft mc) {
        if (!holdingForward || mc == null || mc.gameSettings == null) return;
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), false);
        holdingForward = false;
    }

    @Override
    protected void onDisable() {
        releaseForward(Minecraft.getMinecraft());
        oreTarget = null;
        digTarget = null;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.playerController != null) mc.playerController.resetBlockRemoving();
    }
}
