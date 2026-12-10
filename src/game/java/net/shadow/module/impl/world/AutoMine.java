package net.shadow.module.impl.world;

import net.minecraft.client.Minecraft;
import net.minecraft.util.math.RayTraceResult;
import net.shadow.core.ClientCore;
import net.shadow.event.events.TickEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class AutoMine extends Module {
    public AutoMine() { super("AutoMine", "Continuously mine the targeted block", Category.WORLD); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(TickEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player == null || mc.world == null || mc.objectMouseOver == null
                    || mc.objectMouseOver.typeOfHit != RayTraceResult.Type.BLOCK) return;
            mc.playerController.onPlayerDamageBlock(mc.objectMouseOver.getBlockPos(), mc.objectMouseOver.sideHit);
        }, this);
    }
}
