package net.shadow.module.impl.player;

import net.minecraft.client.Minecraft;
import net.minecraft.init.Items;
import net.minecraft.inventory.ClickType;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class InventoryCleaner extends Module {
    private long lastDrop;

    public InventoryCleaner() { super("InventoryCleaner", "Drop common low-value items", Category.PLAYER); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.currentScreen != null || System.currentTimeMillis() - lastDrop < 500L) return;
            for (int slot = 9; slot < 45; slot++) {
                if (!mc.player.inventoryContainer.getSlot(slot).getHasStack()) continue;
                net.minecraft.item.Item item = mc.player.inventoryContainer.getSlot(slot).getStack().getItem();
                if (item == Items.ROTTEN_FLESH || item == Items.POISONOUS_POTATO || item == Items.SPIDER_EYE) {
                    mc.playerController.windowClick(mc.player.inventoryContainer.windowId, slot, 1,
                            ClickType.THROW, mc.player);
                    lastDrop = System.currentTimeMillis();
                    break;
                }
            }
        }, this);
    }
}
