package dev.voidex.module;

public enum ModuleCategory {
    HUD("HUD"),
    PLAYER("Player"),
    VISUALS("Visuals"),
    MISC("Misc");

    private final String displayName;

    ModuleCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
