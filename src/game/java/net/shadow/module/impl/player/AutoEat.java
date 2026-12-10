package net.shadow.module.impl.player;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;

public class AutoEat extends Module {
    private final NumberSetting food = new NumberSetting("Food", 14.0, 1.0, 20.0, 1.0);
    private int previousSlot = -1;

    public AutoEat() {
        super("AutoEat", "Eat food when hunger is low", Category.PLAYER);
        addSetting(food);
    }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.world == null || mc.currentScreen != null
                    || mc.player.getFoodStats().getFoodLevel() >= food.getInt()) {
                restoreSlot(mc);
                return;
            }
            if (mc.player.isHandActive()) return;
            for (int slot = 0; slot < 9; slot++) {
                ItemStack stack = mc.player.inventory.getStackInSlot(slot);
                if (stack.getItem() instanceof ItemFood) {
                    if (previousSlot < 0) previousSlot = mc.player.inventory.currentItem;
                    mc.player.inventory.currentItem = slot;
                    mc.playerController.processRightClick(mc.player, mc.world, EnumHand.MAIN_HAND);
                    return;
                }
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
