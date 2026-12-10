package net.shadow.module.impl.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.entity.Entity;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class Freecam extends Module {
    private static final int CAMERA_ENTITY_ID = Integer.MIN_VALUE + 71;
    private EntityOtherPlayerMP camera;

    public Freecam() { super("Freecam", "Move the camera independently of the player", Category.PLAYER); }

    @Override protected void onEnable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null) return;
        camera = new EntityOtherPlayerMP(mc.world, mc.player.getGameProfile());
        camera.copyLocationAndAnglesFrom(mc.player);
        camera.noClip = true;
        camera.setInvisible(true);
        mc.world.addEntityToWorld(CAMERA_ENTITY_ID, camera);
        mc.setRenderViewEntity(camera);
    }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (camera == null || mc.player == null || mc.world == null || mc.gameSettings == null) return;
            if (camera.world != mc.world) {
                setEnabled(false);
                return;
            }
            camera.rotationYaw = mc.player.rotationYaw;
            camera.rotationPitch = mc.player.rotationPitch;
            float forward = mc.player.moveForward;
            float strafe = mc.player.moveStrafing;
            double yaw = Math.toRadians(camera.rotationYaw);
            double speed = 0.35;
            camera.setPosition(camera.posX + (-Math.sin(yaw) * forward + Math.cos(yaw) * strafe) * speed,
                    camera.posY + (mc.gameSettings.keyBindJump.isKeyDown() ? speed
                            : mc.gameSettings.keyBindSneak.isKeyDown() ? -speed : 0.0),
                    camera.posZ + (Math.cos(yaw) * forward + Math.sin(yaw) * strafe) * speed);
        }, this);
    }

    @Override protected void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world != null && camera != null) mc.world.removeEntityFromWorld(CAMERA_ENTITY_ID);
        if (mc.player != null) mc.setRenderViewEntity(mc.player);
        camera = null;
    }
}
