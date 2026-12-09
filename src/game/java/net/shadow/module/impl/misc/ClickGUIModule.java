package net.shadow.module.impl.misc;

import net.minecraft.client.Minecraft;
import net.shadow.gui.ClickGuiScreen;
import net.shadow.module.Category;
import net.shadow.module.Module;

public class ClickGUIModule extends Module {
    public ClickGUIModule() {
        super("ClickGUI", "Opens the Click GUI", Category.MISC, 54);
    }
    @Override protected void onEnable() {
        Minecraft.getMinecraft().displayGuiScreen(new ClickGuiScreen());
        setEnabled(false);
    }
}
