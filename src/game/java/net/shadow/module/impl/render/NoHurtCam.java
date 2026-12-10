package net.shadow.module.impl.render;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class NoHurtCam extends Module {
    public NoHurtCam() { super("NoHurtCam", "Disable the hurt camera effect", Category.RENDER); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player != null) mc.player.hurtTime = 0;
        }, this);
    }
}
