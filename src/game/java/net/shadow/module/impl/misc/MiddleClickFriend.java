package net.shadow.module.impl.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.shadow.core.ClientCore;
import net.shadow.event.events.MouseEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class MiddleClickFriend extends Module {
    public MiddleClickFriend() { super("MiddleClickFriend", "Toggle the targeted player as a friend", Category.MISC); }

    @Override protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(MouseEvent.class, event -> {
            if (!event.isPressed() || event.getButton() != 2) return;
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.objectMouseOver == null || !(mc.objectMouseOver.entityHit instanceof EntityPlayer)) return;
            String name = mc.objectMouseOver.entityHit.getName();
            if (ClientCore.getInstance().getFriendManager().isFriend(name)) {
                ClientCore.getInstance().getFriendManager().remove(name);
            } else {
                ClientCore.getInstance().getFriendManager().add(name);
            }
        }, this);
    }
}
