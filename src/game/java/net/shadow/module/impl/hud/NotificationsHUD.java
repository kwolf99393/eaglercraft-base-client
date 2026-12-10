package net.shadow.module.impl.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.shadow.core.ClientCore;
import net.shadow.event.events.Render2DEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.util.NotificationManager;

import java.util.List;

public class NotificationsHUD extends Module {
    public NotificationsHUD() {
        super("Notifications", "On-screen notifications", Category.HUD);
        setEnabled(true);
    }

    @Override
    protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(Render2DEvent.class, event -> {
            if (ClientCore.getInstance().isPanic()) return;
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.fontRendererObj == null) return;
            ScaledResolution resolution = new ScaledResolution(mc);
            List<NotificationManager.Note> notes = ClientCore.getInstance()
                    .getNotificationManager().getActive();
            int y = resolution.getScaledHeight() - 12;
            for (int i = notes.size() - 1; i >= 0; i--) {
                String text = notes.get(i).text;
                int width = mc.fontRendererObj.getStringWidth(text);
                int x = resolution.getScaledWidth() - width - 8;
                Gui.drawRect(x - 3, y - 2, resolution.getScaledWidth() - 2, y + 10, 0xB0202020);
                mc.fontRendererObj.drawStringWithShadow(text, x, y, 0xFFFFFFFF);
                y -= 14;
            }
        }, this);
    }
}
