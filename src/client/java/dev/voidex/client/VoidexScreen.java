package dev.voidex.client;

import dev.voidex.module.Module;
import dev.voidex.module.ModuleCategory;
import dev.voidex.module.VoidexModules;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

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
                    Component.literal((target == selectedCategory ? "◆  " : "   ") + target.getDisplayName() + "  " + enabledCount(target) + "/" + VoidexModules.MANAGER.getModules(target).size()),
                    button -> this.minecraft.gui.setScreen(new VoidexScreen(target))
            ).bounds(left + 10, categoryY, sidebarWidth - 18, 22).build());
            categoryY += 29;
        }

        List<Module> modules = VoidexModules.MANAGER.getModules(selectedCategory);
        int moduleY = top + 72;
        for (Module module : modules) {
            this.addRenderableWidget(Button.builder(
                    Component.literal(module.getName() + "     " + (module.isEnabled() ? "● ON" : "○ OFF")),
                    button -> {
                        module.toggle();
                        this.minecraft.gui.setScreen(new VoidexScreen(selectedCategory));
                    }
            ).bounds(left + sidebarWidth + 18, moduleY, panelWidth - sidebarWidth - 34, 24).build());
            moduleY += 34;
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
        graphics.text(this.font, Component.literal(enabledCount(selectedCategory) + " ACTIVE  /  " + modulesCount(selectedCategory) + " MODULES"), contentX, top + 37, 0xFFAAA6B8, false);

        List<Module> modules = VoidexModules.MANAGER.getModules(selectedCategory);
        int rowY = top + 101;
        for (Module module : modules) {
            graphics.text(this.font, Component.literal(module.getDescription()), contentX + 2, rowY, 0xFFAAA6B8, false);
            rowY += 34;
        }
        if (modules.isEmpty()) {
            graphics.text(this.font, Component.literal("No modules in this category yet."), contentX + 2, top + 82, 0xFFAAA6B8, false);
        }

        graphics.text(this.font, Component.literal("RCTRL  •  TOGGLE MENU"), left + 16, top + panelHeight - 22, 0xFF777183, false);
    }

    private static int enabledCount(ModuleCategory category) {
        int count = 0;
        for (Module module : VoidexModules.MANAGER.getModules(category)) {
            if (module.isEnabled()) {
                count++;
            }
        }
        return count;
    }

    private static int modulesCount(ModuleCategory category) {
        return VoidexModules.MANAGER.getModules(category).size();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
