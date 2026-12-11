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
            {0xFF48A9FF, 0xFF101722, 0xFF0B111A, 0xFF182536},
            {0xFF9B5CFF, 0xFF181522, 0xFF100D18, 0xFF251B35},
            {0xFF36D6B0, 0xFF101B1B, 0xFF0A1212, 0xFF18302C},
            {0xFFFF6688, 0xFF1D141A, 0xFF120C10, 0xFF321C27}
    };
    private static int themeIndex = 0;

    private final ModuleCategory selectedCategory;
    private final String selectedModuleName;
    private final String searchQuery;
    private final int windowWidth;
    private final int windowHeight;

    private EditBox searchBox;
    private boolean resizing;
    private int resizeStartX;
    private int resizeStartY;
    private int startWidth;
    private int startHeight;

    public VoidexScreen() {
        this(ModuleCategory.HUD, null, "", 720, 440);
    }

    private VoidexScreen(ModuleCategory category, String selectedModuleName, String searchQuery,
                         int windowWidth, int windowHeight) {
        super(Component.literal("VOIDEX Eclipse"));
        this.selectedCategory = category;
        this.selectedModuleName = selectedModuleName;
        this.searchQuery = searchQuery;
        this.windowWidth = windowWidth;
        this.windowHeight = windowHeight;
    }

    private int accent() { return THEMES[themeIndex][0]; }
    private int panelColor() { return THEMES[themeIndex][1]; }
    private int sidebarColor() { return THEMES[themeIndex][2]; }
    private int cardColor() { return THEMES[themeIndex][3]; }

    @Override
    protected void init() {
        int panelWidth = Math.min(Math.max(520, windowWidth), this.width - 20);
        int panelHeight = Math.min(Math.max(340, windowHeight), this.height - 20);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;

        int tabY = top + 54;
        int tabX = left + 18;
        int tabWidth = 82;
        for (ModuleCategory category : ModuleCategory.values()) {
            ModuleCategory target = category;
            this.addRenderableWidget(Button.builder(
                    Component.literal(target.getDisplayName().toUpperCase(Locale.ROOT)),
                    button -> open(target, null, currentSearch(), panelWidth, panelHeight)
            ).bounds(tabX, tabY, tabWidth, 22).build());
            tabX += tabWidth + 7;
        }

        searchBox = new EditBox(this.font, left + panelWidth - 218, top + 53, 198, 22,
                Component.literal("Search modules"));
        searchBox.setHint(Component.literal("Search modules..."));
        searchBox.setMaxLength(48);
        searchBox.setValue(searchQuery);
        this.addRenderableWidget(searchBox);

        List<Module> visible = visibleModules();
        int contentX = left + 18;
        int contentY = top + 94;
        int contentWidth = panelWidth - 260;
        int cardWidth = Math.max(210, contentWidth);
        int rowY = contentY;
        for (Module module : visible) {
            this.addRenderableWidget(Button.builder(
                    Component.literal((module.isEnabled() ? "●  " : "○  ") + module.getName()
                            + (module.isEnabled() ? "     ON" : "     OFF")),
                    button -> {
                        module.toggle();
                        open(selectedCategory, selectedModuleName, currentSearch(), panelWidth, panelHeight);
                    }
            ).bounds(contentX, rowY, cardWidth, 25).build());

            this.addRenderableWidget(Button.builder(
                    Component.literal("DETAILS"),
                    button -> open(selectedCategory, module.getName(), currentSearch(), panelWidth, panelHeight)
            ).bounds(contentX + cardWidth - 72, rowY, 68, 25).build());
            rowY += 31;
        }

        this.addRenderableWidget(Button.builder(
                Component.literal("APPLY SEARCH"),
                button -> open(selectedCategory, selectedModuleName, currentSearch(), panelWidth, panelHeight)
        ).bounds(left + panelWidth - 218, top + 81, 198, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("THEME  " + (themeIndex + 1) + "/4"),
                button -> {
                    themeIndex = (themeIndex + 1) % THEMES.length;
                    open(selectedCategory, selectedModuleName, currentSearch(), panelWidth, panelHeight);
                }
        ).bounds(left + 18, top + panelHeight - 36, 112, 22).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("DONE"),
                button -> this.onClose()
        ).bounds(left + panelWidth - 92, top + panelHeight - 36, 74, 22).build());
    }

    private String currentSearch() {
        return searchBox == null ? searchQuery : searchBox.getValue();
    }

    private List<Module> visibleModules() {
        String query = searchQuery.toLowerCase(Locale.ROOT).trim();
        List<Module> result = new ArrayList<>();
        for (Module module : VoidexModules.MANAGER.getModules(selectedCategory)) {
            if (query.isEmpty()
                    || module.getName().toLowerCase(Locale.ROOT).contains(query)
                    || module.getDescription().toLowerCase(Locale.ROOT).contains(query)) {
                result.add(module);
            }
        }
        return result;
    }

    private void open(ModuleCategory category, String moduleName, String query, int width, int height) {
        this.minecraft.gui.setScreen(new VoidexScreen(category, moduleName, query, width, height));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int panelWidth = Math.min(Math.max(520, windowWidth), this.width - 20);
        int panelHeight = Math.min(Math.max(340, windowHeight), this.height - 20);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        int accent = accent();

        // Eclipse window shell.
        graphics.fill(left - 2, top - 2, left + panelWidth + 2, top + panelHeight + 2, accent);
        graphics.fill(left, top, left + panelWidth, top + panelHeight, panelColor());
        graphics.fill(left, top, left + panelWidth, top + 43, sidebarColor());
        graphics.fill(left + 16, top + 41, left + panelWidth - 16, top + 42, 0x553D536B);
        graphics.fill(left + 16, top + 88, left + panelWidth - 16, top + 89, 0x553D536B);

        // Animated electric-blue header accent.
        int pulse = (int) (Math.sin(System.currentTimeMillis() / 420.0) * 22.0) + 48;
        int glow = (pulse << 24) | (accent & 0x00FFFFFF);
        graphics.fill(left, top, left + panelWidth, top + 3, glow);

        super.extractRenderState(graphics, mouseX, mouseY, delta);

        graphics.text(this.font, Component.literal("VOIDEX"), left + 18, top + 13, 0xFFFFFFFF, true);
        graphics.text(this.font, Component.literal("E C L I P S E   /   CLIENT INTERFACE"), left + 92, top + 15,
                0xFF9EB0C4, false);
        graphics.text(this.font, Component.literal("ACTIVE  " + activeCount() + "  /  " + VoidexModules.MANAGER.getModules().size()),
                left + panelWidth - 180, top + 15, accent, true);

        graphics.text(this.font, Component.literal(selectedCategory.getDisplayName().toUpperCase(Locale.ROOT)),
                left + 18, top + 79, 0xFFFFFFFF, true);
        graphics.text(this.font, Component.literal("MODULES  /  " + visibleModules().size() + " RESULTS"),
                left + 18, top + 91, 0xFF91A0B3, false);

        // Selected module details panel.
        int detailsX = left + panelWidth - 232;
        int detailsY = top + 116;
        graphics.fill(detailsX, detailsY, left + panelWidth - 18, top + panelHeight - 52, cardColor());
        graphics.text(this.font, Component.literal("MODULE DETAILS"), detailsX + 12, detailsY + 12, accent, true);
        Module selected = selectedModule();
        if (selected == null) {
            graphics.text(this.font, Component.literal("Select DETAILS on a module"),
                    detailsX + 12, detailsY + 38, 0xFFB4C0CF, false);
            graphics.text(this.font, Component.literal("to view its information."),
                    detailsX + 12, detailsY + 51, 0xFFB4C0CF, false);
        } else {
            graphics.text(this.font, Component.literal(selected.getName()), detailsX + 12, detailsY + 38,
                    0xFFFFFFFF, true);
            graphics.text(this.font, Component.literal(selected.isEnabled() ? "STATUS  ENABLED" : "STATUS  DISABLED"),
                    detailsX + 12, detailsY + 56, selected.isEnabled() ? accent : 0xFF9AA6B5, false);
            drawWrappedDescription(graphics, selected.getDescription(), detailsX + 12, detailsY + 78,
                    panelWidth - 258);
        }

        if (visibleModules().isEmpty()) {
            graphics.text(this.font, Component.literal("No matching modules. Try another search."),
                    left + 22, top + 116, 0xFFB4C0CF, false);
        }

        graphics.text(this.font, Component.literal("DRAG THE LOWER-RIGHT CORNER TO RESIZE"),
                left + panelWidth - 252, top + panelHeight - 22, 0xFF71849A, false);
        graphics.fill(left + panelWidth - 10, top + panelHeight - 10,
                left + panelWidth, top + panelHeight, accent);
    }

    private void drawWrappedDescription(GuiGraphicsExtractor graphics, String description,
                                        int x, int y, int maxWidth) {
        StringBuilder line = new StringBuilder();
        int lineY = y;
        for (String word : description.split(" ")) {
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
        if (!line.isEmpty()) {
            graphics.text(this.font, Component.literal(line.toString()), x, lineY, 0xFFB4C0CF, false);
        }
    }

    private Module selectedModule() {
        if (selectedModuleName == null) return null;
        return VoidexModules.MANAGER.getModule(selectedModuleName).orElse(null);
    }

    private static int activeCount() {
        int count = 0;
        for (Module module : VoidexModules.MANAGER.getModules()) {
            if (module.isEnabled()) count++;
        }
        return count;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int panelWidth = Math.min(Math.max(520, windowWidth), this.width - 20);
        int panelHeight = Math.min(Math.max(340, windowHeight), this.height - 20);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        if (button == 0 && mouseX >= left + panelWidth - 12 && mouseY >= top + panelHeight - 12) {
            resizing = true;
            resizeStartX = (int) mouseX;
            resizeStartY = (int) mouseY;
            startWidth = panelWidth;
            startHeight = panelHeight;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (resizing && button == 0) {
            // Size is retained when the screen is reopened; the window remains centered.
            int newWidth = Math.max(520, Math.min(this.width - 20, startWidth + (int) mouseX - resizeStartX));
            int newHeight = Math.max(340, Math.min(this.height - 20, startHeight + (int) mouseY - resizeStartY));
            this.minecraft.gui.setScreen(new VoidexScreen(selectedCategory, selectedModuleName,
                    currentSearch(), newWidth, newHeight));
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        resizing = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
