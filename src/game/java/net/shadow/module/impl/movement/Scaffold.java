package net.shadow.module.impl.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class Scaffold extends Module {
    private long lastPlace;

    public Scaffold() { super("Scaffold", "Place blocks beneath the player", Category.MOVEMENT); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.world == null || mc.currentScreen != null) return;
            BlockPos target = new BlockPos(mc.player.posX, mc.player.getEntityBoundingBox().minY - 1.0, mc.player.posZ);
            if (!mc.world.isAirBlock(target) || System.currentTimeMillis() - lastPlace < 150L) return;
            int previousSlot = mc.player.inventory.currentItem;
            for (int slot = 0; slot < 9; slot++) {
                if (!(mc.player.inventory.getStackInSlot(slot).getItem() instanceof ItemBlock)
                        || mc.player.inventory.getStackInSlot(slot).getItem() == ItemBlock.getItemFromBlock(Blocks.AIR)) continue;
                mc.player.inventory.currentItem = slot;
                BlockPos neighbor = target.down();
                mc.playerController.processRightClickBlock(mc.player, mc.world, neighbor, EnumFacing.UP,
                        new Vec3d(target.getX() + 0.5, target.getY(), target.getZ() + 0.5), EnumHand.MAIN_HAND);
                mc.player.swingArm(EnumHand.MAIN_HAND);
                mc.player.inventory.currentItem = previousSlot;
                lastPlace = System.currentTimeMillis();
                break;
            }
        }, this);
    }
}
