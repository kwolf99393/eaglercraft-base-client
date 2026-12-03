package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;
import net.minecraft.client.gui.FontRenderer;
import net.lax1dude.eaglercraft.Mouse;

import java.util.ArrayList;
import java.util.List;

public class CPSDisplay extends Module {

    public Setting.NumberSetting posX = new Setting.NumberSetting("X", 2, 0, 1000, 1);
    public Setting.NumberSetting posY = new Setting.NumberSetting("Y", 26, 0, 1000, 1);

    private final List<Long> leftClicks = new ArrayList<>();
    private final List<Long> rightClicks = new ArrayList<>();
    private boolean lastLeft;
    private boolean lastRight;

    public CPSDisplay() {
        super("CPS", Category.HUD);
        this.description = "Shows clicks per second. Change X/Y in settings.";
        settings.add(posX);
        settings.add(posY);
    }

    @Override
    public void onUpdate() {
        long now = System.currentTimeMillis();

        boolean left = Mouse.isButtonDown(0);
        boolean right = Mouse.isButtonDown(1);

        if (left && !lastLeft) leftClicks.add(now);
        if (right && !lastRight) rightClicks.add(now);

        lastLeft = left;
        lastRight = right;

        leftClicks.removeIf(t -> now - t > 1000);
        rightClicks.removeIf(t -> now - t > 1000);
    }

    public void render(FontRenderer fr) {
        if (!isEnabled()) return;
        String text = "CPS: " + leftClicks.size() + " | " + rightClicks.size();
        fr.drawStringWithShadow(text, (float) posX.getValue().intValue(), (float) posY.getValue().intValue(), 0xFFFFFF);
    }
}
