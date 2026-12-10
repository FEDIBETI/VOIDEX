package dev.voidex.module;

public final class VoidexModules {
    public static final ModuleManager MANAGER = new ModuleManager();

    public static final Module FPS = new Module(
            "FPS",
            "Displays your current frames per second.",
            ModuleCategory.HUD
    ) { };

    public static final Module COORDINATES = new Module(
            "Coordinates",
            "Displays your current X, Y and Z position.",
            ModuleCategory.HUD
    ) { };

    private VoidexModules() {
    }

    public static void initialize() {
        if (!MANAGER.getModules().isEmpty()) {
            return;
        }

        MANAGER.register(FPS);
        MANAGER.register(COORDINATES);
    }
}
