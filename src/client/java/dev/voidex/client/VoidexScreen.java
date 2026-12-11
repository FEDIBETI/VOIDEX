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
            {0xFF36A9FF, 0xFF101722, 0xFF0A1019, 0xFF1A2635},
            {0xFF9B70FF, 0xFF171421, 0xFF0E0B17, 0xFF282039},
            {0xFF36D6B0, 0xFF101B1B, 0xFF091211, 0xFF1A302C},
            {0xFFFF6688, 0xFF1D141A, 0xFF120C10, 0xFF321C27}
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
        int sideWidth = 112;
        int mainLeft = left + sideWidth + 18;
        int mainRight = left + panelWidth - 18;
        int headerY = top + 18;

        searchBox = new EditBox(this.font, mainRight - 242, headerY, 242, 25,
                Component.literal("Search modules"));
        searchBox.setHint(Component.literal("Search modules..."));
        searchBox.setMaxLength(48);
        searchBox.setValue(searchQuery);
        this.addRenderableWidget(searchBox);

        this.addRenderableWidget(Button.builder(Component.literal("SEARCH"),
                button -> open(category, selectedModuleName, searchBox.getValue()))
                .bounds(mainRight - 82, headerY + 32, 82, 20).build());

        int navY = top + 82;
        this.addRenderableWidget(Button.builder(Component.literal("MODULES"),
                button -> open(null, null, searchBox.getValue()))
                .bounds(left + 12, navY, sideWidth - 24, 30).build());
        this.addRenderableWidget(Button.builder(Component.literal("THEME  ↻"),
                button -> {
                    themeIndex = (themeIndex + 1) % THEMES.length;
                    open(category, selectedModuleName, searchBox.getValue());
                }).bounds(left + 12, top + panelHeight - 54, sideWidth - 24, 28).build());

        String[] labels = {"ALL", "HUD", "VISUAL", "GAMEPLAY", "MISC"};
        ModuleCategory[] categories = {null, ModuleCategory.HUD, ModuleCategory.VISUALS,
                ModuleCategory.PLAYER, ModuleCategory.MISC};
        int chipX = mainLeft;
        int chipY = top + panelHeight - 48;
        for (int i = 0; i < labels.length; i++) {
            final ModuleCategory target = categories[i];
            int chipWidth = labels[i].equals("GAMEPLAY") ? 88 : 70;
            this.addRenderableWidget(Button.builder(Component.literal(labels[i]),
                    button -> open(target, null, searchBox.getValue()))
                    .bounds(chipX, chipY, chipWidth, 27).build());
            chipX += chipWidth + 7;
        }

        Module selected = selectedModule();
        int detailWidth = selected == null ? 0 : 220;
        int gridRight = mainRight - detailWidth - (selected == null ? 0 : 14);
        int gridWidth = gridRight - mainLeft;
        int columns = selected == null ? 3 : 2;
        int gap = 12;
        int cardWidth = Math.max(130, (gridWidth - gap * (columns - 1)) / columns);
        int cardHeight = 88;
        int cardY = top + 100;
        List<Module> modules = filteredModules();

        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            int col = i % columns;
            int row = i / columns;
            int x = mainLeft + col * (cardWidth + gap);
            int y = cardY + row * (cardHeight + 12);

            this.addRenderableWidget(Button.builder(
                    Component.literal(module.getName() + (module.isEnabled() ? "   • ON" : "   • OFF")),
                    button -> {
                        module.toggle();
                        open(category, selectedModuleName, searchBox.getValue());
                    })
                    .bounds(x, y + 34, cardWidth, 28).build());

            this.addRenderableWidget(Button.builder(Component.literal("⚙"),
                    button -> open(category, module.getName(), searchBox.getValue()))
                    .bounds(x + cardWidth - 30, y + 4, 26, 24).build());
        }

        if (selected != null) {
            int detailX = mainRight - detailWidth;
            this.addRenderableWidget(Button.builder(
                    Component.literal(selected.isEnabled() ? "DISABLE MODULE" : "ENABLE MODULE"),
                    button -> {
                        selected.toggle();
                        open(category, selected.getName(), searchBox.getValue());
                    }).bounds(detailX + 10, top + 270, detailWidth - 20, 28).build());
            this.addRenderableWidget(Button.builder(Component.literal("CLOSE DETAILS"),
                    button -> open(category, null, searchBox.getValue()))
                    .bounds(detailX + 10, top + panelHeight - 88, detailWidth - 20, 25).build());
        }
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
        int sideWidth = 112;
        int mainLeft = left + sideWidth + 18;
        int mainRight = left + panelWidth - 18;
        int accent = accent();

        graphics.fill(left - 2, top - 2, left + panelWidth + 2, top + panelHeight + 2, 0xFF05080D);
        graphics.fill(left, top, left + panelWidth, top + panelHeight, panel());
        graphics.fill(left, top, left + sideWidth, top + panelHeight, sidebar());
        graphics.fill(left + sideWidth, top, left + sideWidth + 1, top + panelHeight, 0x553C5269);
        graphics.fill(left, top, left + panelWidth, top + 3, accent);
        graphics.fill(mainLeft, top + 57, mainRight, top + 58, 0x553C5269);
        graphics.fill(mainLeft, top + panelHeight - 61, mainRight, top + panelHeight - 60, 0x553C5269);

        super.extractRenderState(graphics);

        graphics.text(this.font, Component.literal("V"), left + 38, top + 22, accent, true);
        graphics.text(this.font, Component.literal("VOIDEX"), left + 17, top + 48, 0xFFFFFFFF, true);
        graphics.text(this.font, Component.literal("CLIENT"), left + 34, top + 62, 0xFF8293A8, false);
        graphics.text(this.font, Component.literal("MODULES"), left + 20, top + 96, 0xFFFFFFFF, true);
        graphics.text(this.font, Component.literal("ECLIPSE INTERFACE"), mainLeft, top + 22, 0xFF9EADC0, false);
        graphics.text(this.font, Component.literal("ACTIVE  " + activeCount() + " / "
                + VoidexModules.MANAGER.getModules().size()), mainLeft, top + 43, accent, true);
        graphics.text(this.font, Component.literal(filteredModules().size() + " MODULES"),
                mainLeft, top + 72, 0xFF8E9DB0, false);

        int detailWidth = selectedModule() == null ? 0 : 220;
        int gridRight = mainRight - detailWidth - (detailWidth == 0 ? 0 : 14);
        int gridWidth = gridRight - mainLeft;
        int columns = selectedModule() == null ? 3 : 2;
        int gap = 12;
        int cardWidth = Math.max(130, (gridWidth - gap * (columns - 1)) / columns);
        int cardHeight = 88;
        int cardY = top + 100;
        List<Module> modules = filteredModules();
        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            int col = i % columns;
            int row = i / columns;
            int x = mainLeft + col * (cardWidth + gap);
            int y = cardY + row * (cardHeight + 12);
            graphics.fill(x, y, x + cardWidth, y + cardHeight, card());
            graphics.fill(x, y, x + cardWidth, y + 2, module.isEnabled() ? accent : 0xFF354253);
            graphics.text(this.font, Component.literal(module.getName()), x + 11, y + 13,
                    0xFFFFFFFF, true);
            graphics.text(this.font, Component.literal(module.getCategory().getDisplayName().toUpperCase(Locale.ROOT)),
                    x + 11, y + 25, 0xFF91A0B3, false);
            graphics.text(this.font, Component.literal(module.isEnabled() ? "ACTIVE" : "INACTIVE"),
                    x + 11, y + 70, module.isEnabled() ? accent : 0xFF9AA6B5, false);
        }

        Module selected = selectedModule();
        if (selected != null) {
            int x = mainRight - 220;
            int y = top + 100;
            graphics.fill(x, y, mainRight, top + panelHeight - 76, card());
            graphics.fill(x, y, mainRight, y + 2, accent);
            graphics.text(this.font, Component.literal("MODULE SETTINGS"), x + 12, y + 14, accent, true);
            graphics.text(this.font, Component.literal(selected.getName()), x + 12, y + 38, 0xFFFFFFFF, true);
            graphics.text(this.font, Component.literal("STATUS"), x + 12, y + 62, 0xFF91A0B3, false);
            graphics.text(this.font, Component.literal(selected.isEnabled() ? "ENABLED" : "DISABLED"),
                    x + 12, y + 76, selected.isEnabled() ? accent : 0xFF9AA6B5, true);
            graphics.text(this.font, Component.literal("DESCRIPTION"), x + 12, y + 112, 0xFF91A0B3, false);
            drawWrapped(graphics, selected.getDescription(), x + 12, y + 128, 194);
            graphics.text(this.font, Component.literal("CATEGORY"), x + 12, y + 202, 0xFF91A0B3, false);
            graphics.text(this.font, Component.literal(selected.getCategory().getDisplayName()),
                    x + 12, y + 216, 0xFFFFFFFF, false);
        }

        if (modules.isEmpty()) {
            graphics.text(this.font, Component.literal("No modules found. Try another search."),
                    mainLeft + 12, top + 122, 0xFFB4C0CF, false);
        }
        graphics.text(this.font, Component.literal("RIGHT CONTROL  •  CLOSE"), mainLeft,
                top + panelHeight - 39, 0xFF71849A, false);
        graphics.text(this.font, Component.literal("VOIDEX  /  0.6.0-BETA"),
                mainRight - 140, top + panelHeight - 39, 0xFF71849A, false);
    }

    private void drawWrapped(GuiGraphicsExtractor graphics, String value, int x, int y, int maxWidth) {
        StringBuilder line = new StringBuilder();
        int lineY = y;
        for (String word : value.split(" ")) {
            String candidate = line.isEmpty() ? word : line + " " + word;
            if (this.font.width(candidate) > maxWidth && !line.isEmpty()) {
                graphics.text(this.font, Component.literal(line.toString()), x, lineY, 0xFFB4C0CF, false);
                lineY += 12;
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
