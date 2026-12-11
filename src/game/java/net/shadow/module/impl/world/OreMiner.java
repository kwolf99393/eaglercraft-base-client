package net.shadow.module.impl.world;

import net.minecraft.block.Block;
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
 * Finds ores in range, walks toward them, mines when close.
 * Simple — no full pathfinding, just face + walk + break.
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
    private final BooleanSetting sprint = new BooleanSetting("Sprint", true);

    private BlockPos target;
    private boolean holdingForward;

    public OreMiner() {
        super("OreMiner", "Walk to ores and mine them", Category.WORLD);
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
            target = null;
            return;
        }

        if (target == null || !isWantedOre(mc, target)) {
            target = findOre(mc);
        }
        if (target == null) {
            releaseForward(mc);
            return;
        }

        faceBlock(mc, target);

        double distSq = mc.player.getDistanceSq(
                target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);
        double mine = mineRange.getValue();

        if (distSq > mine * mine) {
            // Walk toward it
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), true);
            holdingForward = true;
            if (sprint.isEnabled()
                    && !mc.player.isSneaking()
                    && mc.player.getFoodStats().getFoodLevel() > 6) {
                mc.player.setSprinting(true);
            }
            // Jump if blocked a bit
            if (mc.player.onGround && mc.player.isCollidedHorizontally) {
                mc.player.jump();
            }
            return;
        }

        // Close enough — stop walking and mine
        releaseForward(mc);

        EnumFacing face = closestFace(mc, target);
        if (mc.playerController.getIsHittingBlock()) {
            mc.playerController.onPlayerDamageBlock(target, face);
        } else {
            mc.playerController.clickBlock(target, face);
        }
        mc.player.swingArm(EnumHand.MAIN_HAND);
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
        target = null;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.playerController != null) mc.playerController.resetBlockRemoving();
    }
}
