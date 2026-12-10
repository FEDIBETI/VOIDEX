package dev.voidex.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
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
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_GUI.consumeClick()) {
                if (client.gui.screen() instanceof VoidexScreen) {
                    client.gui.setScreen(null);
                } else {
                    client.gui.setScreen(new VoidexScreen());
                }
            }
        });

        LOGGER.info("VOIDEX client initialized. Press Right Control to open the ClickGUI.");
    }
}
