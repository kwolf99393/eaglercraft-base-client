package net.shadow.module.impl.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumHand;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;

public class TriggerBot extends Module {
    private final NumberSetting cps = new NumberSetting("CPS", 8.0, 1.0, 20.0, 1.0);
    private long lastAttack;

    public TriggerBot() {
        super("TriggerBot", "Attack the entity under the crosshair", Category.COMBAT);
        addSetting(cps);
    }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.currentScreen != null || mc.objectMouseOver == null) return;
            Entity target = mc.objectMouseOver.entityHit;
            if (!(target instanceof EntityLivingBase) || ((EntityLivingBase) target).getHealth() <= 0.0F
                    || target == mc.player
                    || !mc.player.canEntityBeSeen(target)) return;
            if (target instanceof net.minecraft.entity.player.EntityPlayer) {
                String name = target.getName();
                if (ClientCore.getInstance().getFriendManager().isFriend(name)) return;
                net.shadow.module.Module antiBot = ClientCore.getInstance().getModuleManager().getModule("AntiBot");
                if (antiBot instanceof net.shadow.module.impl.misc.AntiBot && antiBot.isEnabled()
                        && ((net.shadow.module.impl.misc.AntiBot) antiBot)
                                .isBot((net.minecraft.entity.player.EntityPlayer) target)) return;
            }
            long now = System.currentTimeMillis();
            if (now - lastAttack < 1000.0 / cps.getValue()
                    || mc.player.getCooledAttackStrength(0.5F) < 0.9F) return;
            mc.playerController.attackEntity(mc.player, target);
            mc.player.swingArm(EnumHand.MAIN_HAND);
            lastAttack = now;
        }, this);
    }
}
