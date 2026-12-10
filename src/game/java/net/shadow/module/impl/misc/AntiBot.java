package net.shadow.module.impl.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class AntiBot extends Module {
    public AntiBot() { super("AntiBot", "Ignore unlisted player entities", Category.MISC); }

    public boolean isBot(EntityPlayer player) {
        Minecraft mc = Minecraft.getMinecraft();
        return player == null || player == mc.player || player.ticksExisted < 5
                || mc.getConnection() == null || mc.getConnection().getPlayerInfo(player.getUniqueID()) == null;
    }
}
