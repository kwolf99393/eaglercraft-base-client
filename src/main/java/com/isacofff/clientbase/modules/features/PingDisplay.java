package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;

public class PingDisplay extends Module {

    public PingDisplay() {
        super("Ping", Category.HUD);
        this.description = "Shows your current ping to the server.";
    }
}
