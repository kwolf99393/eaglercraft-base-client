package net.shadow.module.impl.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.inventory.ClickType;
import net.minecraft.item.ItemArmor;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class AutoArmor extends Module {
    private long lastEquip;

    public AutoArmor() { super("AutoArmor", "Equip armor from inventory", Category.COMBAT); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.currentScreen != null
                    || System.currentTimeMillis() - lastEquip < 250L) return;
            for (int slot = 9; slot < 45; slot++) {
                if (!mc.player.inventoryContainer.getSlot(slot).getHasStack()
                        || !(mc.player.inventoryContainer.getSlot(slot).getStack().getItem() instanceof ItemArmor)) continue;
                ItemArmor armor = (ItemArmor) mc.player.inventoryContainer.getSlot(slot).getStack().getItem();
                int armorContainerSlot;
                switch (armor.getEquipmentSlot()) {
                    case HEAD: armorContainerSlot = 5; break;
                    case CHEST: armorContainerSlot = 6; break;
                    case LEGS: armorContainerSlot = 7; break;
                    case FEET: armorContainerSlot = 8; break;
                    default: continue;
                }
                if (!mc.player.inventoryContainer.getSlot(armorContainerSlot).getHasStack()) {
                    mc.playerController.windowClick(mc.player.inventoryContainer.windowId, slot, 0,
                            ClickType.QUICK_MOVE, mc.player);
                    lastEquip = System.currentTimeMillis();
                    break;
                }
            }
        }, this);
    }
}
