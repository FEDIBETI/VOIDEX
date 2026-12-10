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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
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
            drawHudLine(graphics, "FPS  " + client.getFps(), y, 105);
            y += 17;
        }

        if (VoidexModules.PING.isEnabled()) {
            var connection = client.getConnection();
            var playerInfo = connection == null ? null : connection.getPlayerInfo(client.player.getUUID());
            String ping = playerInfo == null ? "--" : playerInfo.getLatency() + " ms";
            drawHudLine(graphics, "PING  " + ping, y, 120);
            y += 17;
        }

        if (VoidexModules.COORDINATES.isEnabled()) {
            var position = client.player.blockPosition();
            String coordinates = "XYZ  " + position.getX() + "  " + position.getY() + "  " + position.getZ();
            drawHudLine(graphics, coordinates, y, 174);
            y += 17;
        }

        if (VoidexModules.ARMOR_STATUS.isEnabled()) {
            EquipmentSlot[] armorSlots = {
                    EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
            };
            String[] labels = {"HELM", "CHEST", "LEGS", "BOOTS"};
            boolean hasArmor = false;

            for (int i = 0; i < armorSlots.length; i++) {
                ItemStack stack = client.player.getItemBySlot(armorSlots[i]);
                if (stack.isEmpty()) {
                    continue;
                }

                hasArmor = true;
                String durability = stack.isDamageableItem()
                        ? (stack.getMaxDamage() - stack.getDamageValue()) + "/" + stack.getMaxDamage()
                        : "UNBREAKABLE";
                int width = Math.max(130, client.font.width(labels[i] + "  " + durability) + 18);
                drawHudLine(graphics, labels[i] + "  " + durability, y, width);
                y += 16;
            }

            if (!hasArmor) {
                drawHudLine(graphics, "ARMOR  NONE EQUIPPED", y, 150);
                y += 17;
            }
        }

        if (VoidexModules.SPEED.isEnabled()) {
            var movement = client.player.getDeltaMovement();
            double blocksPerSecond = Math.sqrt(movement.x * movement.x + movement.z * movement.z) * 20.0;
            String speed = String.format(java.util.Locale.ROOT, "%.2f", blocksPerSecond);
            drawHudLine(graphics, "SPEED  " + speed + " m/s", y, 140);
            y += 17;
        }

        if (VoidexModules.FACING.isEnabled()) {
            String facing = client.player.getDirection().getName().toUpperCase(java.util.Locale.ROOT);
            drawHudLine(graphics, "FACING  " + facing, y, 125);
            y += 17;
        }

        if (VoidexModules.CLOCK.isEnabled()) {
            String time = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
            drawHudLine(graphics, "TIME  " + time, y, 105);
            y += 17;
        }

        if (VoidexModules.FOOD_STATS.isEnabled()) {
            var food = client.player.getFoodData();
            String hunger = "FOOD  " + food.getFoodLevel() + "/20";
            String saturation = "SAT  " + String.format(java.util.Locale.ROOT, "%.1f", food.getSaturationLevel());
            drawHudLine(graphics, hunger + "   " + saturation, y, 190);
        }
    }

    private static void drawHudLine(GuiGraphicsExtractor graphics, String text, int y, int width) {
        graphics.fill(7, y - 3, 7 + width, y + 11, 0x990D0B16);
        graphics.fill(7, y - 3, 9, y + 11, 0xFF9B5CFF);
        graphics.text(Minecraft.getInstance().font, Component.literal(text), 14, y, 0xFFFFFFFF, true);
    }
}
