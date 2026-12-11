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
    private static final int BACKDROP = 0x9904070D;
    private static final int WINDOW = 0xFF11101B;
    private static final int SIDEBAR = 0xFF0C0B14;
    private static final int SURFACE = 0xFF211B2D;
    private static final int SURFACE_ALT = 0xFF191522;
    private static final int BORDER = 0xFF393044;
    private static final int TEXT = 0xFFF5F0FA;
    private static final int MUTED = 0xFFAAA1B8;
    private static final int ACCENT = 0xFFAA78FF;
    private static final int ACCENT_DARK = 0xFF7046B5;
    private static final int GREEN = 0xFF8BD6B0;

    private final ModuleCategory category;
    private final String selectedModuleName;
    private final String initialQuery;
    private EditBox searchBox;

    public VoidexScreen() {
        this(null, null, "");
    }

    private VoidexScreen(ModuleCategory category, String selectedModuleName, String query) {
        super(Component.literal("VOIDEX"));
        this.category = category;
        this.selectedModuleName = selectedModuleName;
        this.initialQuery = query;
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(1180, this.width - 28);
        int panelHeight = Math.min(760, this.height - 28);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        int side = Math.max(132, Math.min(176, panelWidth / 5));
        int cx = left + side + 28;
        int right = left + panelWidth - 26;
        int contentWidth = right - cx;

        addRenderableWidget(Button.builder(Component.literal("ALL MODULES"),
                b -> open(null, null, currentQuery())).bounds(left + 12, top + 112, side - 24, 28).build());
        addCategory("HUD", ModuleCategory.HUD, left, top, side);
        addCategory("VISUALS", ModuleCategory.VISUALS, left, top, side);
        addCategory("PLAYER", ModuleCategory.PLAYER, left, top, side);
        addCategory("MISC", ModuleCategory.MISC, left, top, side);

        if (selectedModuleName != null) {
            addRenderableWidget(Button.builder(Component.literal("←  BACK TO MODULES"),
                    b -> open(category, null, currentQuery()))
                    .bounds(cx, top + 104, 150, 28).build());
            Module selected = selectedModule();
            if (selected != null) {
                addRenderableWidget(Button.builder(Component.literal(selected.isEnabled()
                                ? "DISABLE MODULE" : "ENABLE MODULE"),
                        b -> {
                            selected.toggle();
                            open(category, selected.getName(), currentQuery());
                        }).bounds(cx, top + 250, 160, 32).build());
            }
            return;
        }

        searchBox = new EditBox(this.font, right - 270, top + 28, 270, 26,
                Component.literal("Search modules"));
        searchBox.setHint(Component.literal("Search modules..."));
        searchBox.setMaxLength(48);
        searchBox.setValue(initialQuery);
        addRenderableWidget(searchBox);
        addRenderableWidget(Button.builder(Component.literal("SEARCH"),
                b -> open(category, null, searchBox.getValue()))
                .bounds(right - 104, top + 60, 104, 24).build());

        List<Module> modules = filteredModules();
        int gap = 12;
        int columns = contentWidth >= 690 ? 3 : contentWidth >= 430 ? 2 : 1;
        int cardWidth = (contentWidth - gap * (columns - 1)) / columns;
        int cardHeight = panelHeight < 540 ? 88 : 104;
        int step = cardHeight + 12;
        int gridTop = top + 148;
        int bottom = top + panelHeight - 48;
        int rows = Math.max(1, (bottom - gridTop + 12) / step);
        int visible = Math.min(modules.size(), rows * columns);

        for (int i = 0; i < visible; i++) {
            Module module = modules.get(i);
            int x = cx + (i % columns) * (cardWidth + gap);
            int y = gridTop + (i / columns) * step;
            addRenderableWidget(Button.builder(Component.literal(module.isEnabled() ? "ON" : "OFF"),
                    b -> {
                        module.toggle();
                        open(category, null, currentQuery());
                    }).bounds(x + cardWidth - 62, y + cardHeight - 31, 52, 22).build());
            addRenderableWidget(Button.builder(Component.literal("DETAILS  ›"),
                    b -> open(category, module.getName(), currentQuery()))
                    .bounds(x + 10, y + cardHeight - 31, 82, 22).build());
        }
    }

    private void addCategory(String label, ModuleCategory target, int left, int top, int side) {
        int y = switch (target) {
            case HUD -> top + 148;
            case VISUALS -> top + 184;
            case PLAYER -> top + 220;
            case MISC -> top + 256;
        };
        addRenderableWidget(Button.builder(Component.literal(label),
                b -> open(target, null, currentQuery()))
                .bounds(left + 12, y, side - 24, 28).build());
    }

    private String currentQuery() {
        return searchBox == null ? initialQuery : searchBox.getValue();
    }

    private List<Module> filteredModules() {
        String query = initialQuery.toLowerCase(Locale.ROOT).trim();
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
    public void extractRenderState(GuiGraphicsExtractor g) {
        int panelWidth = Math.min(1180, this.width - 28);
        int panelHeight = Math.min(760, this.height - 28);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        int side = Math.max(132, Math.min(176, panelWidth / 5));
        int cx = left + side + 28;
        int right = left + panelWidth - 26;
        int contentWidth = right - cx;

        g.fill(0, 0, this.width, this.height, BACKDROP);
        g.fill(left - 2, top - 2, left + panelWidth + 2, top + panelHeight + 2, 0xFF05040A);
        g.fill(left, top, left + panelWidth, top + panelHeight, WINDOW);
        g.fill(left, top, left + side, top + panelHeight, SIDEBAR);
        g.fill(left, top, left + panelWidth, top + 5, ACCENT);
        g.fill(left + side, top, left + side + 1, top + panelHeight, BORDER);
        g.fill(cx, top + 94, right, top + 95, BORDER);
        super.extractRenderState(g);

        g.text(this.font, Component.literal("V"), left + 24, top + 28, ACCENT, true);
        g.text(this.font, Component.literal("VOIDEX"), left + 24, top + 58, TEXT, true);
        g.text(this.font, Component.literal("CLIENT"), left + 24, top + 76, MUTED, false);
        g.text(this.font, Component.literal("MODULE CONTROL"),
                cx, top + 28, TEXT, true);
        g.text(this.font, Component.literal("A cleaner way to manage your client"),
                cx, top + 48, MUTED, false);
        g.text(this.font, Component.literal("ACTIVE  " + activeCount() + " / "
                + VoidexModules.MANAGER.getModules().size()), cx, top + 70, ACCENT, true);

        if (selectedModuleName != null) {
            drawDetails(g, cx, right, top, panelHeight);
        } else {
            g.text(this.font, Component.literal(category == null ? "ALL MODULES"
                    : category.getDisplayName().toUpperCase(Locale.ROOT)),
                    cx, top + 112, TEXT, true);
            g.text(this.font, Component.literal(filteredModules().size() + " AVAILABLE"),
                    right - 92, top + 112, MUTED, false);

            List<Module> modules = filteredModules();
            int gap = 12;
            int columns = contentWidth >= 690 ? 3 : contentWidth >= 430 ? 2 : 1;
            int cardWidth = (contentWidth - gap * (columns - 1)) / columns;
            int cardHeight = panelHeight < 540 ? 88 : 104;
            int step = cardHeight + 12;
            int gridTop = top + 148;
            int bottom = top + panelHeight - 48;
            int rows = Math.max(1, (bottom - gridTop + 12) / step);
            int visible = Math.min(modules.size(), rows * columns);

            for (int i = 0; i < visible; i++) {
                Module module = modules.get(i);
                int x = cx + (i % columns) * (cardWidth + gap);
                int y = gridTop + (i / columns) * step;
                g.fill(x, y, x + cardWidth, y + cardHeight, SURFACE);
                g.fill(x, y, x + cardWidth, y + 3, module.isEnabled() ? ACCENT : BORDER);
                g.text(this.font, Component.literal(module.getName()), x + 12, y + 12, TEXT, true);
                g.text(this.font, Component.literal(module.getCategory().getDisplayName().toUpperCase(Locale.ROOT)),
                        x + 12, y + 30, MUTED, false);
                String description = module.getDescription();
                if (this.font.width(description) > cardWidth - 24) {
                    while (!description.isEmpty() && this.font.width(description + "...") > cardWidth - 24) {
                        description = description.substring(0, description.length() - 1);
                    }
                    description += "...";
                }
                g.text(this.font, Component.literal(description), x + 12, y + 48, MUTED, false);
                g.fill(x + cardWidth - 66, y + cardHeight - 35,
                        x + cardWidth - 10, y + cardHeight - 9,
                        module.isEnabled() ? 0xFF392A50 : SURFACE_ALT);
                g.text(this.font, Component.literal(module.isEnabled() ? "ACTIVE" : "OFF"),
                        x + cardWidth - 58, y + cardHeight - 27,
                        module.isEnabled() ? ACCENT : MUTED, true);
            }
            if (modules.isEmpty()) {
                g.text(this.font, Component.literal("NO MATCHING MODULES"),
                        cx + 8, gridTop + 18, MUTED, true);
                g.text(this.font, Component.literal("Try another search or select a different category."),
                        cx + 8, gridTop + 38, MUTED, false);
            } else if (visible < modules.size()) {
                g.text(this.font, Component.literal("Showing " + visible + " of " + modules.size()
                        + " modules. Narrow the list using categories or search."),
                        cx, top + panelHeight - 30, MUTED, false);
            }
        }

        g.text(this.font, Component.literal("RIGHT CONTROL  •  CLOSE"),
                cx, top + panelHeight - 26, MUTED, false);
        g.text(this.font, Component.literal("VOIDEX  /  0.6.0-BETA"),
                right - 132, top + panelHeight - 26, MUTED, false);
    }

    private void drawDetails(GuiGraphicsExtractor g, int cx, int right, int top, int panelHeight) {
        Module selected = selectedModule();
        if (selected == null) return;
        g.text(this.font, Component.literal("MODULE DETAILS"), cx, top + 112, TEXT, true);
        g.fill(cx, top + 144, right, top + 145, BORDER);
        g.fill(cx, top + 164, right, top + 310, SURFACE);
        g.fill(cx, top + 164, cx + 4, top + 310, ACCENT);
        g.text(this.font, Component.literal(selected.getName()), cx + 20, top + 184, TEXT, true);
        g.text(this.font, Component.literal(selected.getCategory().getDisplayName().toUpperCase(Locale.ROOT)),
                cx + 20, top + 207, ACCENT, false);
        g.text(this.font, Component.literal("DESCRIPTION"), cx + 20, top + 242, MUTED, true);
        drawWrapped(g, selected.getDescription(), cx + 20, top + 262, right - cx - 40);
        g.text(this.font, Component.literal("CURRENT STATE"), cx, top + 342, MUTED, true);
        g.text(this.font, Component.literal(selected.isEnabled() ? "ENABLED" : "DISABLED"),
                cx, top + 364, selected.isEnabled() ? GREEN : MUTED, true);
        g.text(this.font, Component.literal("CONFIGURATION"), cx, top + 408, MUTED, true);
        g.text(this.font, Component.literal("This module currently has no extra settings."),
                cx, top + 430, TEXT, false);
        g.text(this.font, Component.literal("The module toggle above controls its actual state."),
                cx, top + 450, MUTED, false);
    }

    private void drawWrapped(GuiGraphicsExtractor g, String value, int x, int y, int maxWidth) {
        StringBuilder line = new StringBuilder();
        int lineY = y;
        for (String word : value.split(" ")) {
            String candidate = line.isEmpty() ? word : line + " " + word;
            if (this.font.width(candidate) > maxWidth && !line.isEmpty()) {
                g.text(this.font, Component.literal(line.toString()), x, lineY, TEXT, false);
                lineY += 14;
                line.setLength(0);
                line.append(word);
            } else {
                if (!line.isEmpty()) line.append(' ');
                line.append(word);
            }
        }
        if (!line.isEmpty()) g.text(this.font, Component.literal(line.toString()), x, lineY, TEXT, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
