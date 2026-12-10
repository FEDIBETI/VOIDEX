package dev.voidex.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.voidex.module.VoidexModules;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class VoidexClient implements ClientModInitializer {
    public static final String MOD_ID = "voidex";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(MOD_ID, "main")
    );

    private static final KeyMapping OPEN_GUI = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.voidex.open_gui",
                    InputConstants.Type.KEYBOARD,
                    InputConstants.KEY_RCONTROL,
                    CATEGORY
            )
    );

    @Override
    public void onInitializeClient() {
        VoidexModules.initialize();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_GUI.consumeClick()) {
                if (client.gui.screen() instanceof VoidexScreen) {
                    client.gui.setScreen(null);
                } else {
                    client.gui.setScreen(new VoidexScreen());
                }
            }
        });

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                Identifier.fromNamespaceAndPath(MOD_ID, "module_hud"),
                VoidexClient::renderHud
        );

        LOGGER.info("VOIDEX client initialized. Press Right Control to open the ClickGUI.");
    }

    private static void renderHud(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.gui.hud.isHidden()) {
            return;
        }

        int y = 8;
        if (VoidexModules.FPS.isEnabled()) {
            graphics.fill(7, y - 3, 112, y + 11, 0x990D0B16);
            graphics.fill(7, y - 3, 9, y + 11, 0xFF9B5CFF);
            graphics.text(client.font, Component.literal("FPS  " + client.getFps()), 14, y, 0xFFFFFFFF, true);
            y += 17;
        }

        if (VoidexModules.COORDINATES.isEnabled()) {
            var position = client.player.blockPosition();
            String coordinates = "XYZ  " + position.getX() + "  " + position.getY() + "  " + position.getZ();
            graphics.fill(7, y - 3, 174, y + 11, 0x990D0B16);
            graphics.fill(7, y - 3, 9, y + 11, 0xFF9B5CFF);
            graphics.text(client.font, Component.literal(coordinates), 14, y, 0xFFFFFFFF, true);
        }
    }
}
