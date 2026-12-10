package net.shadow.module.impl.render;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.Render2DEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.util.RenderOverlay;

public class Tracers extends Module {
    public Tracers() { super("Tracers", "Show nearby player directions and distances", Category.RENDER); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(Render2DEvent.class, event ->
                RenderOverlay.drawTracerList(Minecraft.getMinecraft()), this);
    }
}
