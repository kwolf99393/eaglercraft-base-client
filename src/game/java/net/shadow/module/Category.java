package net.shadow.module;

public enum Category {
    COMBAT("Combat"), MOVEMENT("Movement"), PLAYER("Player"),
    RENDER("Render"), WORLD("World"), MISC("Misc"), HUD("HUD");
    public final String displayName;
    Category(String displayName) { this.displayName = displayName; }
}
