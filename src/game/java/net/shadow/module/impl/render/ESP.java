package net.shadow.module.impl.render;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.event.events.Render2DEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.util.RenderOverlay;

public class ESP extends Module {
    public ESP() { super("ESP", "Show nearby players on the HUD", Category.RENDER); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(Render2DEvent.class, event ->
                RenderOverlay.drawPlayerList(Minecraft.getMinecraft(), "Players", 0xFFFF5555), this);
    }
}
