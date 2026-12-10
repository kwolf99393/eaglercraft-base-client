package net.shadow.module.impl.hud;

import net.minecraft.client.Minecraft;
import net.shadow.core.ClientCore;
import net.shadow.module.Module;
import net.shadow.module.settings.BooleanSetting;
import net.shadow.module.settings.ColorSetting;

import java.util.ArrayList;
import java.util.List;

public class ArrayListHUD extends HudModule {
    private final ColorSetting color = new ColorSetting("Color", 0xFF55FFFF);
    private final BooleanSetting rainbow = new BooleanSetting("Rainbow", false);

    public ArrayListHUD() {
        super("ArrayList", "Enabled modules list", -1, 2);
        addSetting(color);
        addSetting(rainbow);
        setEnabled(true);
    }

    private List<Module> enabled() {
        return new ArrayList<>(ClientCore.getInstance().getModuleManager().getEnabledModules());
    }

    @Override public int width(Minecraft mc) {
        int w = 40;
        for (Module m : enabled()) w = Math.max(w, mc.fontRendererObj.getStringWidth(m.getName()));
        return w;
    }

    @Override public int height(Minecraft mc) { return enabled().size() * 10; }

    @Override public void draw(Minecraft mc, int x, int y) {
        List<Module> mods = enabled();
        mods.sort((a, b) -> Integer.compare(
                mc.fontRendererObj.getStringWidth(b.getName()),
                mc.fontRendererObj.getStringWidth(a.getName())));
        int width = width(mc);
        long time = System.currentTimeMillis();
        for (Module m : mods) {
            int c = color.getValue();
            if (rainbow.isEnabled()) {
                float hue = ((time / 20) % 360 + y * 3) / 360f;
                c = net.shadow.util.ColorUtil.hsbToRgb(hue, 0.7f, 1.0f);
            }
            int w = mc.fontRendererObj.getStringWidth(m.getName());
            mc.fontRendererObj.drawStringWithShadow(m.getName(), x + width - w, y, c);
            y += 10;
        }
    }
}
