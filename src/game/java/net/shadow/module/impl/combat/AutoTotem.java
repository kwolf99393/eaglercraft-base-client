package net.shadow.module.impl.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.inventory.ClickType;
import net.minecraft.init.Items;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class AutoTotem extends Module {
    public AutoTotem() { super("AutoTotem", "Move a totem into the offhand", Category.COMBAT); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.currentScreen != null
                    || mc.player.inventory.offHandInventory.get(0).getItem() == Items.TOTEM_OF_UNDYING) return;
            for (int slot = 9; slot < 45; slot++) {
                if (!mc.player.inventoryContainer.getSlot(slot).getHasStack()
                        || mc.player.inventoryContainer.getSlot(slot).getStack().getItem() != Items.TOTEM_OF_UNDYING) continue;
                int window = mc.player.inventoryContainer.windowId;
                mc.playerController.windowClick(window, slot, 0, ClickType.PICKUP, mc.player);
                mc.playerController.windowClick(window, 45, 0, ClickType.PICKUP, mc.player);
                mc.playerController.windowClick(window, slot, 0, ClickType.PICKUP, mc.player);
                break;
            }
        }, this);
    }
}
