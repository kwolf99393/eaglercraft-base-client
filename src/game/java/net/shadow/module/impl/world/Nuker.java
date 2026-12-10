package net.shadow.module.impl.world;

import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;

public class Nuker extends Module {
    private final NumberSetting radius = new NumberSetting("Radius", 2.0, 1.0, 4.0, 1.0);
    private BlockPos target;

    public Nuker() {
        super("Nuker", "Mine nearby blocks while holding attack", Category.WORLD);
        addSetting(radius);
    }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.world == null || mc.gameSettings == null
                    || !mc.gameSettings.keyBindAttack.isKeyDown()) {
                target = null;
                return;
            }
            int r = radius.getInt();
            if (target == null || mc.world.isAirBlock(target)) {
                target = null;
                BlockPos center = new BlockPos(mc.player);
                double nearest = Double.MAX_VALUE;
                for (int x = -r; x <= r; x++) {
                    for (int y = -r; y <= r; y++) {
                        for (int z = -r; z <= r; z++) {
                            BlockPos candidate = center.add(x, y, z);
                            if (mc.world.isAirBlock(candidate)) continue;
                            double distance = mc.player.getDistanceSq(candidate.getX() + 0.5,
                                    candidate.getY() + 0.5, candidate.getZ() + 0.5);
                            if (distance < nearest) {
                                nearest = distance;
                                target = candidate;
                            }
                        }
                    }
                }
            }
            if (target == null) return;
            if (mc.playerController.getIsHittingBlock()) {
                mc.playerController.onPlayerDamageBlock(target, EnumFacing.UP);
            } else {
                mc.playerController.clickBlock(target, EnumFacing.UP);
            }
        }, this);
    }

    @Override protected void onDisable() { target = null; }
}
