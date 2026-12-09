package net.shadow.module.impl.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.network.play.server.SPacketEntityVelocity;
import net.shadow.core.ClientCore;
import net.shadow.event.events.PacketReceiveEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.NumberSetting;

public class Velocity extends Module {
    private final NumberSetting horizontal = new NumberSetting("Horizontal", 0.0, 0.0, 100.0, 1.0);
    private final NumberSetting vertical = new NumberSetting("Vertical", 0.0, 0.0, 100.0, 1.0);
    public Velocity() {
        super("Velocity", "Reduces knockback", Category.COMBAT);
        addSetting(horizontal); addSetting(vertical);
    }
    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(PacketReceiveEvent.class, e -> {
            if (!(e.getPacket() instanceof SPacketEntityVelocity)) return;
            SPacketEntityVelocity p = (SPacketEntityVelocity) e.getPacket();
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || p.getEntityID() != mc.player.getEntityId()) return;
            double hx = horizontal.getValue() / 100.0;
            double vx = vertical.getValue() / 100.0;
            if (hx == 0 && vx == 0) { e.setCancelled(true); return; }
            if (hx < 1.0 || vx < 1.0) {
                e.setCancelled(true);
                mc.player.motionX *= hx;
                mc.player.motionY *= vx;
                mc.player.motionZ *= hx;
            }
        }, this);
    }
}
