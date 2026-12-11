package net.shadow.module.impl.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.MathHelper;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.BooleanSetting;
import net.shadow.module.settings.NumberSetting;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Chase — like TriggerBot, but walks toward the target and hits when in range.
 */
public class Chase extends Module {
    private final NumberSetting range = new NumberSetting("Range", 12.0, 3.0, 32.0, 0.5);
    private final NumberSetting attackRange = new NumberSetting("AttackRange", 3.5, 2.0, 6.0, 0.1);
    private final NumberSetting aps = new NumberSetting("APS", 10.0, 1.0, 20.0, 0.5);
    private final BooleanSetting players = new BooleanSetting("Players", true);
    private final BooleanSetting mobs = new BooleanSetting("Mobs", false);
    private final BooleanSetting walls = new BooleanSetting("ThroughWalls", false);
    private final BooleanSetting sprint = new BooleanSetting("Sprint", true);
    private final BooleanSetting attack = new BooleanSetting("Attack", true);
    private final BooleanSetting jump = new BooleanSetting("Jump", false);

    private long lastAttack;
    private boolean holdingForward;

    public Chase() {
        super("Chase", "Walk toward nearest target and attack", Category.COMBAT);
        addSetting(range);
        addSetting(attackRange);
        addSetting(aps);
        addSetting(players);
        addSetting(mobs);
        addSetting(walls);
        addSetting(sprint);
        addSetting(attack);
        addSetting(jump);
    }

    @Override
    protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, this::onTick, this);
    }

    private void onTick(TickEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null || mc.currentScreen != null) {
            releaseForward(mc);
            return;
        }

        EntityLivingBase target = findTarget(mc);
        if (target == null) {
            releaseForward(mc);
            return;
        }

        float[] rots = rotations(mc.player, target);
        mc.player.rotationYaw = rots[0];
        mc.player.rotationPitch = MathHelper.clamp(rots[1], -90.0f, 90.0f);

        // Hold forward so we walk toward them (yaw already faces target)
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), true);
        holdingForward = true;

        if (sprint.isEnabled()
                && !mc.player.isSneaking()
                && !mc.player.isElytraFlying()
                && mc.player.getFoodStats().getFoodLevel() > 6) {
            mc.player.setSprinting(true);
        }

        if (jump.isEnabled() && mc.player.onGround) {
            mc.player.jump();
        }

        if (!attack.isEnabled()) return;

        double d = dist(mc.player, target);
        if (d > attackRange.getValue()) return;

        long now = System.currentTimeMillis();
        if (now - lastAttack < 1000.0 / aps.getValue()) return;
        if (mc.player.getCooledAttackStrength(0.5f) < 0.9f) return;

        mc.playerController.attackEntity(mc.player, target);
        mc.player.swingArm(EnumHand.MAIN_HAND);
        lastAttack = now;
    }

    private void releaseForward(Minecraft mc) {
        if (!holdingForward || mc == null || mc.gameSettings == null) return;
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), false);
        holdingForward = false;
    }

    private EntityLivingBase findTarget(Minecraft mc) {
        List<EntityLivingBase> list = new ArrayList<>();
        for (Entity ent : mc.world.loadedEntityList) {
            if (!(ent instanceof EntityLivingBase)) continue;
            EntityLivingBase living = (EntityLivingBase) ent;
            if (living == mc.player || living.isDead || living.getHealth() <= 0) continue;
            if (dist(mc.player, living) > range.getValue()) continue;

            if (living instanceof EntityPlayer) {
                if (!players.isEnabled()) continue;
                if (ClientCore.getInstance().getFriendManager().isFriend(living.getName())) continue;
                Module antiBot = ClientCore.getInstance().getModuleManager().getModule("AntiBot");
                if (antiBot instanceof net.shadow.module.impl.misc.AntiBot && antiBot.isEnabled()
                        && ((net.shadow.module.impl.misc.AntiBot) antiBot)
                        .isBot((EntityPlayer) living)) continue;
            } else if (living instanceof net.minecraft.entity.monster.EntityMob) {
                if (!mobs.isEnabled()) continue;
            } else {
                continue;
            }

            if (!walls.isEnabled() && !mc.player.canEntityBeSeen(living)) continue;
            list.add(living);
        }
        if (list.isEmpty()) return null;
        list.sort(Comparator.comparingDouble(e -> dist(mc.player, e)));
        return list.get(0);
    }

    private static double dist(Entity a, Entity b) {
        double dx = a.posX - b.posX;
        double dy = a.posY - b.posY;
        double dz = a.posZ - b.posZ;
        return MathHelper.sqrt(dx * dx + dy * dy + dz * dz);
    }

    private static float[] rotations(EntityPlayer player, EntityLivingBase target) {
        double dx = target.posX - player.posX;
        double dy = (target.posY + target.getEyeHeight() * 0.9) - (player.posY + player.getEyeHeight());
        double dz = target.posZ - player.posZ;
        double horiz = MathHelper.sqrt(dx * dx + dz * dz);
        float yaw = (float) (MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
        float pitch = (float) (-(MathHelper.atan2(dy, horiz) * 180.0 / Math.PI));
        return new float[]{yaw, pitch};
    }

    @Override
    protected void onDisable() {
        releaseForward(Minecraft.getMinecraft());
        lastAttack = 0L;
    }
}
