package net.shadow.module.impl.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.multiplayer.ServerData;
import net.shadow.core.ClientCore;
import net.shadow.event.events.Render2DEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class ServerInfo extends Module {
    public ServerInfo() { super("ServerInfo", "Display the current server address", Category.MISC); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(Render2DEvent.class, event -> {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.fontRendererObj == null) return;
            ServerData server = mc.getCurrentServerData();
            String text = server == null ? "Singleplayer" : server.serverIP;
            mc.fontRendererObj.drawStringWithShadow(text, 6,
                    new ScaledResolution(mc).getScaledHeight() - 12, 0xFFFFFFFF);
        }, this);
    }
}
