package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;

public class PotionStatus extends Module {

    public PotionStatus() {
        super("Potion Status", Category.HUD);
        this.description = "Displays active potion effects and timers.";
    }
}
