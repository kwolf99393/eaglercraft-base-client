package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import net.minecraft.client.Minecraft;

public class NoFog extends Module {

    public NoFog() {
        super("No Fog", Category.Render);
        this.description = "Removes fog for better visibility.";
    }

    @Override
    public void onEnable() {
        Minecraft.getMinecraft().gameSettings.fog = false;
    }

    @Override
    public void onDisable() {
        Minecraft.getMinecraft().gameSettings.fog = true;
    }
}
