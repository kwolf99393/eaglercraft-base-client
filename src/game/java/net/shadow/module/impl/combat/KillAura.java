package net.shadow.module.impl.combat;

import net.minecraft.client.Minecraft;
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
import net.shadow.module.settings.ModeSetting;
import net.shadow.module.settings.NumberSetting;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class KillAura extends Module {
    private final NumberSetting range = new NumberSetting("Range", 4.2, 2.0, 6.0, 0.1);
    private final NumberSetting aps = new NumberSetting("APS", 10.0, 1.0, 20.0, 0.5);
    private final ModeSetting priority = new ModeSetting("Priority", "Distance", "Distance", "Health", "Angle");
    private final ModeSetting rotation = new ModeSetting("Rotation", "Silent", "Silent", "Client", "None");
    private final NumberSetting fov = new NumberSetting("FOV", 180.0, 30.0, 360.0, 5.0);
    private final BooleanSetting players = new BooleanSetting("Players", true);
    private final BooleanSetting mobs = new BooleanSetting("Mobs", false);
    private final BooleanSetting animals = new BooleanSetting("Animals", false);
    private final BooleanSetting walls = new BooleanSetting("ThroughWalls", false);
    private final BooleanSetting swing = new BooleanSetting("Swing", true);
    private long lastAttack;

    public KillAura() {
        super("KillAura", "Automatically attacks nearby entities", Category.COMBAT);
        addSetting(range); addSetting(aps); addSetting(priority); addSetting(rotation);
        addSetting(fov); addSetting(players); addSetting(mobs); addSetting(animals);
        addSetting(walls); addSetting(swing);
    }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, this::onTick, this);
    }

    private void onTick(TickEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;
        EntityLivingBase target = findTarget(mc);
        if (target == null) return;
        float[] rots = rotations(mc.player, target);
        if (rotation.is("Client")) {
            mc.player.rotationYaw = rots[0];
            mc.player.rotationPitch = rots[1];
        }
        long now = System.currentTimeMillis();
        if (now - lastAttack < 1000.0 / aps.getValue()) return;
        if (mc.player.getCooledAttackStrength(0.5f) < 0.9f) return;
        if (dist(mc.player, target) > range.getValue()) return;
        mc.playerController.attackEntity(mc.player, target);
        if (swing.isEnabled()) mc.player.swingArm(EnumHand.MAIN_HAND);
        lastAttack = now;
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
            } else if (living instanceof net.minecraft.entity.monster.EntityMob) {
                if (!mobs.isEnabled()) continue;
            } else if (living instanceof net.minecraft.entity.passive.EntityAnimal) {
                if (!animals.isEnabled()) continue;
            } else continue;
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
        double dy = (target.posY + target.getEyeHeight()) - (player.posY + player.getEyeHeight());
        double dz = target.posZ - player.posZ;
        double dist = MathHelper.sqrt(dx * dx + dz * dz);
        float yaw = (float) (MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
        float pitch = (float) (-(MathHelper.atan2(dy, dist) * 180.0 / Math.PI));
        return new float[]{yaw, pitch};
    }
}
