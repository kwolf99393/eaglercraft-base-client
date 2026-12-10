package net.shadow.module.impl.hud;

import net.minecraft.client.Minecraft;
import java.util.ArrayList;
import java.util.List;

public class CPS extends HudModule {
    private final List<Long> clicks = new ArrayList<>();
    private boolean wasDown;

    private String text(Minecraft mc) {
        long now = System.currentTimeMillis();
        boolean down = mc.gameSettings.keyBindAttack.isKeyDown();
        if (down && !wasDown) clicks.add(now);
        wasDown = down;
        while (!clicks.isEmpty() && now - clicks.get(0) > 1000L) clicks.remove(0);
        return "CPS: " + clicks.size();
    }

    public CPS() {
        super("CPS", "Clicks per second", 2, 77);
    }

    @Override public int width(Minecraft mc) { return mc.fontRendererObj.getStringWidth(text(mc)); }
    @Override public int height(Minecraft mc) { return 9; }

    @Override public void draw(Minecraft mc, int x, int y) {
        mc.fontRendererObj.drawStringWithShadow(text(mc), x, y, 0xFFFFFF);
    }
}
