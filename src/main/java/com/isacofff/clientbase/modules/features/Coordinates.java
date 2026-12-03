package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

public class Coordinates extends Module {

    public Coordinates() {
        super("Coordinates", Category.HUD);
        this.description = "Shows your current XYZ coordinates on screen.";
    }

    // Drawing is handled via a simple render hook if the base supports it.
    // For now this just stays enabled so it can be expanded.
}
