package dev.voidex.client;

import dev.voidex.module.ModuleCategory;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class VoidexScreen extends Screen {
    private static final int PURPLE = 0xFF9B5CFF;
    private static final int PANEL = 0xF0181822;
    private static final int SIDEBAR = 0xF0101018;
    private final ModuleCategory selectedCategory;

    public VoidexScreen() {
        this(ModuleCategory.HUD);
    }

    public VoidexScreen(ModuleCategory selectedCategory) {
        super(Component.literal("VOIDEX"));
        this.selectedCategory = selectedCategory;
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(500, this.width - 24);
        int panelHeight = Math.min(310, this.height - 24);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        int sidebarWidth = Math.min(126, panelWidth / 3);

        int categoryY = top + 74;
        for (ModuleCategory category : ModuleCategory.values()) {
            ModuleCategory target = category;
            this.addRenderableWidget(Button.builder(
                    Component.literal((target == selectedCategory ? "◆  " : "   ") + target.getDisplayName()),
                    button -> this.minecraft.gui.setScreen(new VoidexScreen(target))
            ).bounds(left + 10, categoryY, sidebarWidth - 18, 22).build());
            categoryY += 29;
        }

        this.addRenderableWidget(Button.builder(
                Component.literal("Done"),
                button -> this.onClose()
        ).bounds(left + panelWidth - 92, top + panelHeight - 32, 78, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        int panelWidth = Math.min(500, this.width - 24);
        int panelHeight = Math.min(310, this.height - 24);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        int sidebarWidth = Math.min(126, panelWidth / 3);

        graphics.fill(left - 2, top - 2, left + panelWidth + 2, top + panelHeight + 2, 0xAA9B5CFF);
        graphics.fill(left, top, left + panelWidth, top + panelHeight, PANEL);
        graphics.fill(left, top, left + sidebarWidth, top + panelHeight, SIDEBAR);
        graphics.fill(left, top, left + panelWidth, top + 3, PURPLE);
        graphics.fill(left + sidebarWidth, top + 48, left + sidebarWidth + 1, top + panelHeight - 12, 0x553F3F50);

        graphics.text(this.font, Component.literal("VOIDEX"), left + 16, top + 15, 0xFFFFFFFF, true);
        graphics.text(this.font, Component.literal("CLIENT  /  26.3"), left + 16, top + 31, 0xFFAAA6B8, false);
        graphics.text(this.font, Component.literal("MODULES"), left + 15, top + 58, 0xFF9B5CFF, false);

        int contentX = left + sidebarWidth + 18;
        graphics.text(this.font, Component.literal(selectedCategory.getDisplayName().toUpperCase()), contentX, top + 20, 0xFFFFFFFF, true);
        graphics.text(this.font, Component.literal("Configure your client modules"), contentX, top + 37, 0xFFAAA6B8, false);

        int cardTop = top + 68;
        int cardRight = left + panelWidth - 16;
        graphics.fill(contentX, cardTop, cardRight, cardTop + 66, 0xFF22212D);
        graphics.fill(contentX, cardTop, contentX + 2, cardTop + 66, PURPLE);
        graphics.text(this.font, Component.literal("MODULE FRAMEWORK"), contentX + 12, cardTop + 12, 0xFFEDEAF5, false);
        graphics.text(this.font, Component.literal("Ready for feature registration"), contentX + 12, cardTop + 31, 0xFFAAA6B8, false);
        graphics.text(this.font, Component.literal("More modules are being added next."), contentX + 12, cardTop + 46, 0xFF8E899D, false);

        graphics.text(this.font, Component.literal("RCTRL  •  TOGGLE MENU"), left + 16, top + panelHeight - 22, 0xFF777183, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
