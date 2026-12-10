package net.shadow.module.impl.world;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class FastLadder extends Module {
    public FastLadder() { super("FastLadder", "Climb ladders more quickly", Category.WORLD); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player != null && mc.player.isOnLadder() && mc.player.moveForward > 0.0F) {
                mc.player.motionY = Math.max(mc.player.motionY, 0.2);
            }
        }, this);
    }
}
