package net.shadow.module.impl.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.CPacketPlayer;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class NoFall extends Module {
    public NoFall() { super("NoFall", "Prevent fall damage", Category.MOVEMENT); }
    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, e -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.player.capabilities.isFlying) return;
            if (mc.player.fallDistance > 2.5f) {
                mc.player.connection.sendPacket(new CPacketPlayer(true));
                mc.player.fallDistance = 0;
            }
        }, this);
    }
}
