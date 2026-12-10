package net.shadow.module.impl.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBow;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;
import net.shadow.util.CombatUtil;

public class BowAimbot extends Module {
    private final NumberSetting range = new NumberSetting("Range", 30.0, 5.0, 80.0, 1.0);

    public BowAimbot() {
        super("BowAimbot", "Aim at nearby players while drawing a bow", Category.COMBAT);
        addSetting(range);
    }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.player.getHeldItemMainhand().getItem() != Items.BOW
                    || !mc.player.isHandActive()) return;
            EntityLivingBase target = CombatUtil.closestPlayer(mc, range.getValue());
            if (target == null) return;
            float[] rotation = CombatUtil.rotations(mc.player, target);
            mc.player.rotationYaw = rotation[0];
            mc.player.rotationPitch = rotation[1];
        }, this);
    }
}
