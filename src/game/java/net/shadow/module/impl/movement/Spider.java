package net.shadow.module.impl.movement;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class Spider extends Module {
    public Spider() { super("Spider", "Climb walls while moving into them", Category.MOVEMENT); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player != null && mc.player.isCollidedHorizontally
                    && (mc.player.moveForward != 0.0F
                    || mc.player.moveStrafing != 0.0F)) mc.player.motionY = 0.2;
        }, this);
    }
}
