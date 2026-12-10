package net.shadow.module.impl.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.ClickType;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class ChestStealer extends Module {
    private long lastTransfer;

    public ChestStealer() { super("ChestStealer", "Transfer chest contents to inventory", Category.PLAYER); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (!(mc.currentScreen instanceof GuiChest) || !(mc.player.openContainer instanceof ContainerChest)
                    || System.currentTimeMillis() - lastTransfer < 100L) return;
            ContainerChest chest = (ContainerChest) mc.player.openContainer;
            int slots = chest.getLowerChestInventory().getSizeInventory();
            for (int slot = 0; slot < slots; slot++) {
                if (chest.getSlot(slot).getHasStack()) {
                    mc.playerController.windowClick(chest.windowId, slot, 0, ClickType.QUICK_MOVE, mc.player);
                    lastTransfer = System.currentTimeMillis();
                    break;
                }
            }
        }, this);
    }
}
