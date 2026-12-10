package net.shadow.module.impl.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;

public class ArmorHUD extends HudModule {
    public ArmorHUD() {
        super("ArmorHUD", "Armor status", 2, 135);
    }

    @Override public int width(Minecraft mc) { return 70; }
    @Override public int height(Minecraft mc) { return 72; }

    @Override public void draw(Minecraft mc, int x, int y) {
        RenderHelper.enableGUIStandardItemLighting();
        int row = 0;
        for (int i = 3; i >= 0; i--) {
            ItemStack stack = mc.player.inventory.armorInventory.get(i);
            if (stack.func_190926_b()) continue;
            mc.getRenderItem().renderItemAndEffectIntoGUI(stack, x, y + row * 18);
            if (stack.isItemStackDamageable()) {
                mc.fontRendererObj.drawStringWithShadow(
                        String.valueOf(stack.getMaxDamage() - stack.getItemDamage()), x + 20, y + row * 18 + 4, 0xFFFFFF);
            }
            row++;
        }
        RenderHelper.disableStandardItemLighting();
    }
}
