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
    private static final int[][] THEMES = {
            {0xFF35A9FF, 0xFF101722, 0xFF0A1019, 0xFF1B2939},
            {0xFF9B78FF, 0xFF171421, 0xFF0E0B17, 0xFF282039},
            {0xFF36D6B0, 0xFF101B1B, 0xFF091211, 0xFF1A302C}
    };
    private static int themeIndex;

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

    private int accent() { return THEMES[themeIndex][0]; }
    private int panel() { return THEMES[themeIndex][1]; }
    private int sidebar() { return THEMES[themeIndex][2]; }
    private int card() { return THEMES[themeIndex][3]; }

    @Override
    protected void init() {
        int panelWidth = Math.min(980, this.width - 24);
        int panelHeight = Math.min(570, this.height - 24);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        int sideWidth = 104;
        int mainLeft = left + sideWidth + 18;
        int mainRight = left + panelWidth - 18;
        int headerY = top + 18;

        if (selectedModuleName != null) {
            addDetailWidgets(left, top, panelHeight, mainLeft, mainRight);
            return;
        }

        searchBox = new EditBox(this.font, mainRight - 250, headerY, 250, 26,
                Component.literal("Search modules"));
        searchBox.setHint(Component.literal("Search modules..."));
        searchBox.setMaxLength(48);
        searchBox.setValue(searchQuery);
        this.addRenderableWidget(searchBox);
        this.addRenderableWidget(Button.builder(Component.literal("SEARCH"),
                button -> open(category, null, searchBox.getValue()))
                .bounds(mainRight - 92, headerY + 32, 92, 22).build());

        this.addRenderableWidget(Button.builder(Component.literal("ALL MODULES"),
                button -> open(null, null, searchBox.getValue()))
                .bounds(left + 10, top + 91, sideWidth - 20, 28).build());

        this.addRenderableWidget(Button.builder(Component.literal("THEME  ↻"),
                button -> {
                    themeIndex = (themeIndex + 1) % THEMES.length;
                    open(category, null, searchBox.getValue());
                }).bounds(left + 10, top + panelHeight - 48, sideWidth - 20, 26).build());

        String[] labels = {"ALL", "HUD", "VISUAL", "PLAYER", "MISC"};
        ModuleCategory[] categories = {null, ModuleCategory.HUD, ModuleCategory.VISUALS,
                ModuleCategory.PLAYER, ModuleCategory.MISC};
        int chipX = mainLeft;
        int chipY = top + panelHeight - 43;
        for (int i = 0; i < labels.length; i++) {
            final ModuleCategory target = categories[i];
            int chipWidth = 62;
            this.addRenderableWidget(Button.builder(Component.literal(labels[i]),
                    button -> open(target, null, searchBox.getValue()))
                    .bounds(chipX, chipY, chipWidth, 25).build());
            chipX += chipWidth + 7;
        }

        List<Module> modules = filteredModules();
        int columns = 3;
        int gap = 10;
        int gridWidth = mainRight - mainLeft;
        int cardWidth = (gridWidth - gap * (columns - 1)) / columns;
        int cardHeight = 62;
        int cardStep = 70;
        int cardY = top + 96;
        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            int col = i % columns;
            int row = i / columns;
            int x = mainLeft + col * (cardWidth + gap);
            int y = cardY + row * cardStep;

            this.addRenderableWidget(Button.builder(
                    Component.literal(module.isEnabled() ? "ON  •  DISABLE" : "OFF  •  ENABLE"),
                    button -> {
                        module.toggle();
                        open(category, null, searchBox.getValue());
                    }).bounds(x + 8, y + 34, cardWidth - 46, 22).build());

            this.addRenderableWidget(Button.builder(Component.literal("⚙"),
                    button -> open(category, module.getName(), searchBox.getValue()))
                    .bounds(x + cardWidth - 34, y + 4, 26, 24).build());
        }
    }

    private void addDetailWidgets(int left, int top, int panelHeight, int mainLeft, int mainRight) {
        Module selected = selectedModule();
        if (selected == null) {
            open(category, null, searchQuery);
            return;
        }
        this.addRenderableWidget(Button.builder(Component.literal("← BACK TO MODULES"),
                button -> open(category, null, searchQuery))
                .bounds(mainLeft, top + 18, 150, 28).build());
        this.addRenderableWidget(Button.builder(
                Component.literal(selected.isEnabled() ? "DISABLE MODULE" : "ENABLE MODULE"),
                button -> {
                    selected.toggle();
                    open(category, selected.getName(), searchQuery);
                }).bounds(mainLeft, top + 180, 180, 30).build());
        this.addRenderableWidget(Button.builder(Component.literal("CLOSE"),
                button -> this.minecraft.gui.setScreen(null))
                .bounds(mainRight - 90, top + panelHeight - 44, 90, 26).build());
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
        int panelWidth = Math.min(980, this.width - 24);
        int panelHeight = Math.min(570, this.height - 24);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        int sideWidth = 104;
        int mainLeft = left + sideWidth + 18;
        int mainRight = left + panelWidth - 18;
        int accent = accent();

        graphics.fill(left - 2, top - 2, left + panelWidth + 2, top + panelHeight + 2, 0xFF05080D);
        graphics.fill(left, top, left + panelWidth, top + panelHeight, panel());
        graphics.fill(left, top, left + sideWidth, top + panelHeight, sidebar());
        graphics.fill(left + sideWidth, top, left + sideWidth + 1, top + panelHeight, 0x553C5269);
        graphics.fill(left, top, left + panelWidth, top + 3, accent);
        graphics.fill(mainLeft, top + 72, mainRight, top + 73, 0x553C5269);
        graphics.fill(mainLeft, top + panelHeight - 57, mainRight, top + panelHeight - 56, 0x553C5269);

        super.extractRenderState(graphics);

        graphics.text(this.font, Component.literal("V"), left + 40, top + 24, accent, true);
        graphics.text(this.font, Component.literal("VOIDEX"), left + 14, top + 49, 0xFFFFFFFF, true);
        graphics.text(this.font, Component.literal("CLIENT"), left + 25, top + 64, 0xFF8293A8, false);

        if (selectedModuleName != null) {
            Module selected = selectedModule();
            if (selected != null) {
                graphics.text(this.font, Component.literal("MODULE SETTINGS"), mainLeft, top + 67,
                        accent, true);
                graphics.text(this.font, Component.literal(selected.getName()), mainLeft, top + 112,
                        0xFFFFFFFF, true);
                graphics.text(this.font, Component.literal("STATUS"), mainLeft, top + 145,
                        0xFF91A0B3, false);
                graphics.text(this.font, Component.literal(selected.isEnabled() ? "ENABLED" : "DISABLED"),
                        mainLeft, top + 160, selected.isEnabled() ? accent : 0xFF9AA6B5, true);
                graphics.text(this.font, Component.literal("DESCRIPTION"), mainLeft, top + 225,
                        0xFF91A0B3, false);
                drawWrapped(graphics, selected.getDescription(), mainLeft, top + 244,
                        Math.max(100, mainRight - mainLeft - 12));
                graphics.text(this.font, Component.literal("CATEGORY  •  "
                                + selected.getCategory().getDisplayName().toUpperCase(Locale.ROOT)),
                        mainLeft, top + 310, 0xFFB4C0CF, false);
            }
        } else {
            graphics.text(this.font, Component.literal("VOIDEX  /  MODULE CONTROL"), mainLeft, top + 20,
                    0xFF9EADC0, false);
            graphics.text(this.font, Component.literal("ACTIVE  " + activeCount() + " / "
                    + VoidexModules.MANAGER.getModules().size()), mainLeft, top + 43, accent, true);
            graphics.text(this.font, Component.literal(filteredModules().size() + " MODULES"),
                    mainLeft, top + 82, 0xFF8E9DB0, false);

            List<Module> modules = filteredModules();
            int columns = 3;
            int gap = 10;
            int gridWidth = mainRight - mainLeft;
            int cardWidth = (gridWidth - gap * (columns - 1)) / columns;
            int cardHeight = 62;
            int cardStep = 70;
            int cardY = top + 96;
            for (int i = 0; i < modules.size(); i++) {
                Module module = modules.get(i);
                int col = i % columns;
                int row = i / columns;
                int x = mainLeft + col * (cardWidth + gap);
                int y = cardY + row * cardStep;
                graphics.fill(x, y, x + cardWidth, y + cardHeight, card());
                graphics.fill(x, y, x + cardWidth, y + 2,
                        module.isEnabled() ? accent : 0xFF354253);
                graphics.text(this.font, Component.literal(module.getName()), x + 10, y + 9,
                        0xFFFFFFFF, true);
                graphics.text(this.font, Component.literal(module.getCategory().getDisplayName().toUpperCase(Locale.ROOT)),
                        x + 10, y + 22, 0xFF91A0B3, false);
                graphics.text(this.font, Component.literal(module.isEnabled() ? "ACTIVE" : "INACTIVE"),
                        x + cardWidth - 54, y + 42,
                        module.isEnabled() ? accent : 0xFF9AA6B5, false);
            }
            if (modules.isEmpty()) {
                graphics.text(this.font, Component.literal("No modules found. Try another search."),
                        mainLeft + 12, top + 122, 0xFFB4C0CF, false);
            }
        }

        graphics.text(this.font, Component.literal("RIGHT CONTROL  •  CLOSE"), mainLeft,
                top + panelHeight - 34, 0xFF71849A, false);
        graphics.text(this.font, Component.literal("VOIDEX  /  0.6.0-BETA"),
                mainRight - 140, top + panelHeight - 34, 0xFF71849A, false);
    }

    private void drawWrapped(GuiGraphicsExtractor graphics, String value, int x, int y, int maxWidth) {
        StringBuilder line = new StringBuilder();
        int lineY = y;
        for (String word : value.split(" ")) {
            String candidate = line.isEmpty() ? word : line + " " + word;
            if (this.font.width(candidate) > maxWidth && !line.isEmpty()) {
                graphics.text(this.font, Component.literal(line.toString()), x, lineY, 0xFFB4C0CF, false);
                lineY += 13;
                line.setLength(0);
                line.append(word);
            } else {
                if (!line.isEmpty()) line.append(' ');
                line.append(word);
            }
        }
        if (!line.isEmpty()) graphics.text(this.font, Component.literal(line.toString()), x, lineY, 0xFFB4C0CF, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
