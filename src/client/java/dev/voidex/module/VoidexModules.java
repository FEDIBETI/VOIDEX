package dev.voidex.module;

import net.minecraft.client.Minecraft;

public final class VoidexModules {
    public static final ModuleManager MANAGER = new ModuleManager();
    private static Double previousGamma;

    public static final Module FPS = new Module(
            "FPS",
            "Displays your current frames per second.",
            ModuleCategory.HUD
    ) { };

    public static final Module PING = new Module(
            "Ping",
            "Displays your current server latency in milliseconds.",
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

    public static final Module SPEED = new Module(
            "Speed",
            "Displays your horizontal movement speed in blocks per second.",
            ModuleCategory.HUD
    ) { };

    public static final Module FACING = new Module(
            "Facing",
            "Displays the direction your player is facing.",
            ModuleCategory.HUD
    ) { };

    public static final Module CLOCK = new Module(
            "Clock",
            "Displays the current local time on your HUD.",
            ModuleCategory.HUD
    ) { };

    public static final Module FULLBRIGHT = new Module(
            "Fullbright",
            "Temporarily sets Minecraft brightness to its maximum.",
            ModuleCategory.VISUALS
    ) {
        @Override
        protected void onEnable() {
            Minecraft client = Minecraft.getInstance();
            if (client != null) {
                previousGamma = client.options.gamma().get();
                client.options.gamma().set(1.0);
            }
        }

        @Override
        protected void onDisable() {
            Minecraft client = Minecraft.getInstance();
            if (client != null && previousGamma != null) {
                client.options.gamma().set(previousGamma);
                previousGamma = null;
            }
        }
    };

    private VoidexModules() {
    }

    public static void initialize() {
        if (!MANAGER.getModules().isEmpty()) {
            return;
        }

        MANAGER.register(FPS);
        MANAGER.register(PING);
        MANAGER.register(COORDINATES);
        MANAGER.register(ARMOR_STATUS);
        MANAGER.register(FOOD_STATS);
        MANAGER.register(SPEED);
        MANAGER.register(FACING);
        MANAGER.register(CLOCK);
        MANAGER.register(FULLBRIGHT);
    }
}
