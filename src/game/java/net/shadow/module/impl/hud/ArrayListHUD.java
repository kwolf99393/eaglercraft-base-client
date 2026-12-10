package net.shadow.module.impl.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.shadow.core.ClientCore;
import net.shadow.event.events.Render2DEvent;
import net.shadow.module.Category;
import net.shadow.module.Module;
import net.shadow.module.settings.BooleanSetting;
import net.shadow.module.settings.ColorSetting;

import java.util.ArrayList;
import java.util.List;

public class ArrayListHUD extends Module {
    private final ColorSetting color = new ColorSetting("Color", 0xFF55FFFF);
    private final BooleanSetting rainbow = new BooleanSetting("Rainbow", false);

    public ArrayListHUD() {
        super("ArrayList", "Enabled modules list", Category.HUD);
        addSetting(color);
        addSetting(rainbow);
        setEnabled(true);
    }

    @Override
    protected void registerListeners() {
        ClientCore.getInstance().getEventBus().register(Render2DEvent.class, this::onRender, this);
    }

    private void onRender(Render2DEvent e) {
        if (ClientCore.getInstance().isPanic()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.fontRendererObj == null) return;
        ScaledResolution sr = new ScaledResolution(mc);
        List<Module> mods = new ArrayList<>(ClientCore.getInstance().getModuleManager().getEnabledModules());
        mods.sort((a, b) -> Integer.compare(
                mc.fontRendererObj.getStringWidth(b.getName()),
                mc.fontRendererObj.getStringWidth(a.getName())));
        int y = 2;
        long time = System.currentTimeMillis();
        for (Module m : mods) {
            int c = color.getValue();
            if (rainbow.isEnabled()) {
                float hue = ((time / 20) % 360 + y * 3) / 360f;
                c = net.shadow.util.ColorUtil.hsbToRgb(hue, 0.7f, 1.0f) | 0xFF000000;
            }
            int w = mc.fontRendererObj.getStringWidth(m.getName());
            mc.fontRendererObj.drawStringWithShadow(m.getName(), sr.getScaledWidth() - w - 2, y, c);
            y += mc.fontRendererObj.FONT_HEIGHT + 1;
        }
    }
}
