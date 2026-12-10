package net.shadow.module.impl.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

public class PotionHUD extends HudModule {
    public PotionHUD() {
        super("PotionHUD", "Active potion effects", 80, 135);
    }

    @Override public int width(Minecraft mc) { return 110; }
    @Override public int height(Minecraft mc) { return Math.max(9, mc.player.getActivePotionEffects().size() * 10); }

    @Override public void draw(Minecraft mc, int x, int y) {
        int row = 0;
        for (PotionEffect effect : mc.player.getActivePotionEffects()) {
            String line = I18n.format(effect.getEffectName()) + " " + (effect.getAmplifier() + 1)
                    + " " + Potion.getPotionDurationString(effect, 1.0F);
            mc.fontRendererObj.drawStringWithShadow(line, x, y + row++ * 10, 0xFFFFFF);
        }
    }
}
