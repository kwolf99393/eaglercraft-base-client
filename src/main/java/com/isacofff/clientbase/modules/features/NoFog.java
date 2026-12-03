package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;

public class NoFog extends Module {

    public NoFog() {
        super("No Fog", Category.Render);
        this.description = "Removes fog for better visibility.";
    }
}
