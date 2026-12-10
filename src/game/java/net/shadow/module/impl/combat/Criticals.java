package net.shadow.module.impl.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.CPacketPlayer;
import net.shadow.core.ClientCore;
import net.shadow.event.events.AttackEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class Criticals extends Module {
    public Criticals() { super("Criticals", "Send critical-hit movement packets", Category.COMBAT); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(AttackEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.player.isInWater()
                    || mc.player.isOnLadder() || mc.player.isElytraFlying()) return;
            mc.player.connection.sendPacket(new CPacketPlayer.Position(
                    mc.player.posX, mc.player.posY + 0.0625, mc.player.posZ, false));
            mc.player.connection.sendPacket(new CPacketPlayer.Position(
                    mc.player.posX, mc.player.posY + 0.001, mc.player.posZ, false));
            mc.player.connection.sendPacket(new CPacketPlayer.Position(
                    mc.player.posX, mc.player.posY, mc.player.posZ, false));
        }, this);
    }
}
