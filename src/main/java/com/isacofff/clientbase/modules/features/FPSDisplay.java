package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;

public class FPSDisplay extends Module {

    public FPSDisplay() {
        super("FPS", Category.HUD);
        this.description = "Displays current frames per second.";
    }
}
