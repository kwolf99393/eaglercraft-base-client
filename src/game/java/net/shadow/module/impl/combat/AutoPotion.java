package net.shadow.module.impl.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.init.Items;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.PotionEffect;
import net.minecraft.init.MobEffects;
import net.minecraft.util.EnumHand;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;

public class AutoPotion extends Module {
    private final NumberSetting health = new NumberSetting("Health", 8.0, 2.0, 18.0, 1.0);
    private long lastUse;

    public AutoPotion() {
        super("AutoPotion", "Use a healing splash potion at low health", Category.COMBAT);
        addSetting(health);
    }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.world == null || mc.currentScreen != null
                    || mc.player.getHealth() > health.getFloat()
                    || System.currentTimeMillis() - lastUse < 1500L) return;
            int previousSlot = mc.player.inventory.currentItem;
            for (int slot = 0; slot < 9; slot++) {
                ItemStack stack = mc.player.inventory.getStackInSlot(slot);
                if (stack.getItem() != Items.SPLASH_POTION || !hasHealingEffect(stack)) continue;
                mc.player.inventory.currentItem = slot;
                float previousPitch = mc.player.rotationPitch;
                mc.player.rotationPitch = 90.0F;
                mc.playerController.processRightClick(mc.player, mc.world, EnumHand.MAIN_HAND);
                mc.player.rotationPitch = previousPitch;
                mc.player.inventory.currentItem = previousSlot;
                lastUse = System.currentTimeMillis();
                break;
            }
        }, this);
    }

    private boolean hasHealingEffect(ItemStack stack) {
        for (PotionEffect effect : PotionUtils.getEffectsFromStack(stack)) {
            if (effect.getPotion() == MobEffects.INSTANT_HEALTH) return true;
        }
        return false;
    }
}
