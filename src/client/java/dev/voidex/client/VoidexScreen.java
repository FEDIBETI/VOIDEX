package dev.voidex.client;

import dev.voidex.module.Module;
import dev.voidex.module.ModuleCategory;
import dev.voidex.module.VoidexModules;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class VoidexScreen extends Screen {
    private static final int BG = 0xF20A0D16;
    private static final int SIDEBAR = 0xFF0D111C;
    private static final int PANEL = 0xFF151B29;
    private static final int CARD = 0xFF1D2638;
    private static final int CARD_HOVER = 0xFF26334A;
    private static final int TEXT = 0xFFF0F4FC;
    private static final int MUTED = 0xFF9AAAC0;
    private static final int ACCENT = 0xFF39A8FF;
    private static final int LINE = 0xFF2B3A50;

    private final ModuleCategory category;
    private final String selectedModuleName;
    private final String searchQuery;
    private EditBox searchBox;

    public VoidexScreen() {
        this(null, null, "");
    }

    private VoidexScreen(ModuleCategory category, String selectedModuleName, String searchQuery) {
        super(Component.literal("VOIDEX"));
        this.category = category;
        this.selectedModuleName = selectedModuleName;
        this.searchQuery = searchQuery;
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(1120, this.width - 32);
        int panelHeight = Math.min(690, this.height - 32);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        int sidebarWidth = Math.max(148, Math.min(176, panelWidth / 6));
        int contentLeft = left + sidebarWidth + 28;
        int contentRight = left + panelWidth - 28;
        int contentWidth = contentRight - contentLeft;

        if (selectedModuleName != null) {
            addDetailWidgets(contentLeft, contentRight, top, panelHeight);
            return;
        }

        searchBox = new EditBox(this.font, contentRight - 246, top + 22, 246, 26,
                Component.literal("Search modules"));
        searchBox.setHint(Component.literal("Search modules..."));
        searchBox.setMaxLength(48);
        searchBox.setValue(searchQuery);
        addRenderableWidget(searchBox);
        addRenderableWidget(Button.builder(Component.literal("GO"),
                button -> open(category, null, searchBox.getValue()))
                .bounds(contentRight - 62, top + 54, 62, 22).build());

        addCategoryButton("ALL MODULES", null, left + 14, top + 118, sidebarWidth - 28);
        addCategoryButton("HUD", ModuleCategory.HUD, left + 14, top + 154, sidebarWidth - 28);
        addCategoryButton("VISUALS", ModuleCategory.VISUALS, left + 14, top + 190, sidebarWidth - 28);
        addCategoryButton("PLAYER", ModuleCategory.PLAYER, left + 14, top + 226, sidebarWidth - 28);
        addCategoryButton("MISC", ModuleCategory.MISC, left + 14, top + 262, sidebarWidth - 28);

        addRenderableWidget(Button.builder(Component.literal("CHANGE THEME"),
                button -> { /* reserved for a real theme settings page */ })
                .bounds(left + 14, top + panelHeight - 56, sidebarWidth - 28, 28).build());

        List<Module> modules = filteredModules();
        int columns = contentWidth >= 690 ? 3 : 2;
        int gap = 12;
        int cardWidth = (contentWidth - gap * (columns - 1)) / columns;
        int cardHeight = 112;
        int cardStep = cardHeight + 12;
        int gridTop = top + 116;
        int availableBottom = top + panelHeight - 54;
        int maxRows = Math.max(1, (availableBottom - gridTop + 12) / cardStep);
        int visibleCount = Math.min(modules.size(), maxRows * columns);

        for (int i = 0; i < visibleCount; i++) {
            Module module = modules.get(i);
            int col = i % columns;
            int row = i / columns;
            int x = contentLeft + col * (cardWidth + gap);
            int y = gridTop + row * cardStep;

            addRenderableWidget(Button.builder(Component.literal("SETTINGS  ›"),
                    button -> open(category, module.getName(), searchBox.getValue()))
                    .bounds(x + cardWidth - 106, y + 78, 98, 24).build());
            addRenderableWidget(Button.builder(Component.literal(module.isEnabled() ? "DISABLE" : "ENABLE"),
                    button -> {
                        module.toggle();
                        open(category, null, searchBox.getValue());
                    }).bounds(x + 8, y + 78, 86, 24).build());
        }
    }

    private void addCategoryButton(String label, ModuleCategory target, int x, int y, int width) {
        addRenderableWidget(Button.builder(Component.literal(label),
                button -> open(target, null, searchBox == null ? searchQuery : searchBox.getValue()))
                .bounds(x, y, width, 28).build());
    }

    private void addDetailWidgets(int contentLeft, int contentRight, int top, int panelHeight) {
        Module selected = selectedModule();
        if (selected == null) {
            open(category, null, searchQuery);
            return;
        }
        addRenderableWidget(Button.builder(Component.literal("←  ALL MODULES"),
                button -> open(category, null, searchQuery))
                .bounds(contentLeft, top + 22, 128, 28).build());
        addRenderableWidget(Button.builder(Component.literal(selected.isEnabled()
                        ? "DISABLE MODULE" : "ENABLE MODULE"),
                button -> {
                    selected.toggle();
                    open(category, selected.getName(), searchQuery);
                }).bounds(contentLeft, top + 220, 164, 32).build());
    }

    private List<Module> filteredModules() {
        String query = searchQuery.toLowerCase(Locale.ROOT).trim();
        List<Module> result = new ArrayList<>();
        for (Module module : VoidexModules.MANAGER.getModules()) {
            if (category != null && module.getCategory() != category) continue;
            if (!query.isEmpty()
                    && !module.getName().toLowerCase(Locale.ROOT).contains(query)
                    && !module.getDescription().toLowerCase(Locale.ROOT).contains(query)) continue;
            result.add(module);
        }
        return result;
    }

    private Module selectedModule() {
        return selectedModuleName == null ? null
                : VoidexModules.MANAGER.getModule(selectedModuleName).orElse(null);
    }

    private void open(ModuleCategory nextCategory, String moduleName, String query) {
        this.minecraft.gui.setScreen(new VoidexScreen(nextCategory, moduleName, query));
    }

    private int activeCount() {
        int count = 0;
        for (Module module : VoidexModules.MANAGER.getModules()) if (module.isEnabled()) count++;
        return count;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int panelWidth = Math.min(1120, this.width - 32);
        int panelHeight = Math.min(690, this.height - 32);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        int sidebarWidth = Math.max(148, Math.min(176, panelWidth / 6));
        int contentLeft = left + sidebarWidth + 28;
        int contentRight = left + panelWidth - 28;
        int contentWidth = contentRight - contentLeft;

        graphics.fill(0, 0, this.width, this.height, 0x88000000);
        graphics.fill(left - 2, top - 2, left + panelWidth + 2, top + panelHeight + 2, 0xFF05070C);
        graphics.fill(left, top, left + panelWidth, top + panelHeight, BG);
        graphics.fill(left, top, left + sidebarWidth, top + panelHeight, SIDEBAR);
        graphics.fill(left, top, left + panelWidth, top + 4, ACCENT);
        graphics.fill(left + sidebarWidth, top, left + sidebarWidth + 1, top + panelHeight, LINE);
        graphics.fill(contentLeft, top + 94, contentRight, top + 95, LINE);
        super.extractRenderState(graphics);

        graphics.text(this.font, Component.literal("V"), left + 22, top + 28, ACCENT, true);
        graphics.text(this.font, Component.literal("VOIDEX"), left + 42, top + 26, TEXT, true);
        graphics.text(this.font, Component.literal("CLIENT"), left + 42, top + 42, MUTED, false);
        graphics.text(this.font, Component.literal("MODULE CONTROL"), contentLeft, top + 26, TEXT, true);
        graphics.text(this.font, Component.literal("A modular Minecraft client"),
                contentLeft, top + 45, MUTED, false);
        graphics.text(this.font, Component.literal("ACTIVE  " + activeCount() + " / "
                + VoidexModules.MANAGER.getModules().size()), contentLeft, top + 70, ACCENT, true);

        if (selectedModuleName != null) {
            Module selected = selectedModule();
            if (selected != null) {
                graphics.text(this.font, Component.literal(selected.getName()),
                        contentLeft, top + 112, TEXT, true);
                graphics.text(this.font, Component.literal(selected.getCategory()
                        .getDisplayName().toUpperCase(Locale.ROOT) + " MODULE"),
                        contentLeft, top + 134, ACCENT, false);
                graphics.fill(contentLeft, top + 164, contentRight, top + 165, LINE);
                graphics.text(this.font, Component.literal("OVERVIEW"),
                        contentLeft, top + 188, MUTED, true);
                drawWrapped(graphics, selected.getDescription(), contentLeft, top + 210,
                        Math.max(120, contentWidth - 24));
                graphics.text(this.font, Component.literal("MODULE STATE"),
                        contentLeft, top + 278, MUTED, true);
                graphics.text(this.font, Component.literal(selected.isEnabled() ? "ENABLED" : "DISABLED"),
                        contentLeft, top + 300, selected.isEnabled() ? ACCENT : MUTED, true);
                graphics.text(this.font, Component.literal("This module has no additional configurable options yet."),
                        contentLeft, top + 350, MUTED, false);
            }
        } else {
            graphics.text(this.font, Component.literal(category == null ? "ALL MODULES"
                    : category.getDisplayName().toUpperCase(Locale.ROOT)),
                    contentLeft, top + 108, TEXT, true);
            graphics.text(this.font, Component.literal(filteredModules().size() + " MODULES"),
                    contentRight - 74, top + 108, MUTED, false);

            List<Module> modules = filteredModules();
            int columns = contentWidth >= 690 ? 3 : 2;
            int gap = 12;
            int cardWidth = (contentWidth - gap * (columns - 1)) / columns;
            int cardHeight = 112;
            int cardStep = cardHeight + 12;
            int gridTop = top + 132;
            int availableBottom = top + panelHeight - 54;
            int maxRows = Math.max(1, (availableBottom - gridTop + 12) / cardStep);
            int visibleCount = Math.min(modules.size(), maxRows * columns);

            for (int i = 0; i < visibleCount; i++) {
                Module module = modules.get(i);
                int col = i % columns;
                int row = i / columns;
                int x = contentLeft + col * (cardWidth + gap);
                int y = gridTop + row * cardStep;
                graphics.fill(x, y, x + cardWidth, y + cardHeight, CARD);
                graphics.fill(x, y, x + cardWidth, y + 3,
                        module.isEnabled() ? ACCENT : LINE);
                graphics.text(this.font, Component.literal(module.getName()),
                        x + 12, y + 13, TEXT, true);
                graphics.text(this.font, Component.literal(module.getCategory()
                        .getDisplayName().toUpperCase(Locale.ROOT)),
                        x + 12, y + 31, MUTED, false);
                graphics.text(this.font, Component.literal(module.isEnabled() ? "● ACTIVE" : "○ INACTIVE"),
                        x + 12, y + 54, module.isEnabled() ? ACCENT : MUTED, false);
            }
            if (modules.isEmpty()) {
                graphics.text(this.font, Component.literal("No modules match that search."),
                        contentLeft + 8, gridTop + 18, MUTED, false);
            } else if (visibleCount < modules.size()) {
                graphics.text(this.font, Component.literal("Showing " + visibleCount + " of "
                        + modules.size() + " modules. Choose a category to narrow the list."),
                        contentLeft, top + panelHeight - 34, MUTED, false);
            }
        }

        graphics.text(this.font, Component.literal("RIGHT CONTROL  •  CLOSE"),
                contentLeft, top + panelHeight - 28, MUTED, false);
        graphics.text(this.font, Component.literal("VOIDEX  /  0.6.0-BETA"),
                contentRight - 132, top + panelHeight - 28, MUTED, false);
    }

    private void drawWrapped(GuiGraphicsExtractor graphics, String value, int x, int y, int maxWidth) {
        StringBuilder line = new StringBuilder();
        int lineY = y;
        for (String word : value.split(" ")) {
            String candidate = line.isEmpty() ? word : line + " " + word;
            if (this.font.width(candidate) > maxWidth && !line.isEmpty()) {
                graphics.text(this.font, Component.literal(line.toString()), x, lineY, 0xFFCBD5E4, false);
                lineY += 14;
                line.setLength(0);
                line.append(word);
            } else {
                if (!line.isEmpty()) line.append(' ');
                line.append(word);
            }
        }
        if (!line.isEmpty()) graphics.text(this.font, Component.literal(line.toString()), x, lineY, 0xFFCBD5E4, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
