package net.shadow.module.impl.player;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class AutoTool extends Module {
    private int previousSlot = -1;

    public AutoTool() { super("AutoTool", "Select the best hotbar tool for the targeted block", Category.PLAYER); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.world == null || mc.objectMouseOver == null
                    || mc.objectMouseOver.typeOfHit != RayTraceResult.Type.BLOCK) {
                restoreSlot(mc);
                return;
            }
            BlockPos pos = mc.objectMouseOver.getBlockPos();
            IBlockState state = mc.world.getBlockState(pos);
            float bestStrength = 1.0F;
            int bestSlot = mc.player.inventory.currentItem;
            for (int slot = 0; slot < 9; slot++) {
                ItemStack stack = mc.player.inventory.getStackInSlot(slot);
                float strength = stack.getStrVsBlock(state);
                if (strength > bestStrength) {
                    bestStrength = strength;
                    bestSlot = slot;
                }
            }
            if (bestSlot != mc.player.inventory.currentItem) {
                if (previousSlot < 0) previousSlot = mc.player.inventory.currentItem;
                mc.player.inventory.currentItem = bestSlot;
            }
        }, this);
    }

    private void restoreSlot(Minecraft mc) {
        if (previousSlot >= 0 && mc.player != null) {
            mc.player.inventory.currentItem = previousSlot;
            previousSlot = -1;
        }
    }

    @Override protected void onDisable() { restoreSlot(Minecraft.getMinecraft()); }
}
