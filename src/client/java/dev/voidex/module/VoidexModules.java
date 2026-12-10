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

    public static final Module ARMOR_STATUS = new Module(
            "Armor Status",
            "Shows equipped armor and remaining durability.",
            ModuleCategory.HUD
    ) { };

    public static final Module FOOD_STATS = new Module(
            "Food Stats",
            "Shows hunger and saturation values.",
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
        MANAGER.register(ARMOR_STATUS);
        MANAGER.register(FOOD_STATS);
    }
}
