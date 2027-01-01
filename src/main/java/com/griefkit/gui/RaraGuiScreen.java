package com.griefkit.gui;

import meteordevelopment.meteorclient.gui.GuiThemes;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.client.gui.DrawContext;
//? if >=1.21.6 {
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
//?}
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * RARA's custom ClickGUI, restyled after OpenHachimi's click GUI: a dark gradient backdrop,
 * floating category panels with gradient headers, animated gradient rows for enabled modules,
 * module tooltips and a filter/search bar. Panels can be dragged by their header, collapsed
 * with a click (or right-click), and reset with Shift+F1.
 */
public final class RaraGuiScreen extends Screen {
    private static final int HEADER_H = 58;
    private static final int FOOTER_H = 22;
    private static final int PANEL_HEADER_H = 26;
    private static final int ROW_H = 23;
    private static final int PANEL_PAD_BOTTOM = 6;
    private static final int PANEL_GAP = 10;
    private static final int TOP_PAD = 6;
    private static final int FIELD_Y = 17;
    private static final int FIELD_H = 20;
    private static final int MAX_SEARCH = 48;

    private final List<Panel> panels = new ArrayList<>();
    private final Map<Category, List<Module>> modulesByCategory = new LinkedHashMap<>();
    private final Map<Module, Float> hoverAnim = new HashMap<>();
    private final List<String> addonPages = new ArrayList<>();
    private final boolean addonPagesEnabled;
    private final int totalModules;

    private String search = "";
    private boolean searchFocused;
    private boolean justFocusedBySlash;
    private int addonIndex;

    private double scroll;
    private double targetScroll;
    private double minScroll;

    private int gridColumns;
    private int gridPanelWidth;
    private int gridStartX;
    private int contentHeight;

    private long lastFrameNanos;
    private double timeSeconds;
    private float frameDt;

    private Panel dragPanel;
    private double dragOffsetX;
    private double dragOffsetY;
    private double dragStartX;
    private double dragStartY;
    private boolean dragMoved;

    private Module hoveredModule;
    private boolean chipHovered;

    public RaraGuiScreen() {
        super(Text.literal("RARA GUI"));

        List<Module> allModules = new ArrayList<>(Modules.get().getAll());
        totalModules = allModules.size();

        List<Category> categories = new ArrayList<>();
        for (Category category : Modules.loopCategories()) {
            if (allModules.stream().anyMatch(module -> module.category == category)) categories.add(category);
        }
        // Show the addon's own categories first, then Meteor's built-in categories.
        categories.sort(Comparator.comparingInt(category -> hasAddonModule(category, allModules) ? 0 : 1));

        int order = 0;
        for (Category category : categories) {
            modulesByCategory.put(category, new ArrayList<>());
            panels.add(new Panel(category, order++));
        }
        for (Module module : allModules) {
            List<Module> list = modulesByCategory.get(module.category);
            if (list != null) list.add(module);
        }
        for (List<Module> list : modulesByCategory.values()) {
            list.sort(Comparator.comparing(module -> module.title.toLowerCase(Locale.ROOT)));
        }

        addonPagesEnabled = true;
        addonPages.add("All Addons");
        if (addonPagesEnabled) {
            addonPages.addAll(allModules.stream()
                .map(RaraGuiScreen::pageName)
                .filter(name -> !name.equals("All Addons"))
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList());
        }
    }

    private static boolean hasAddonModule(Category category, List<Module> modules) {
        for (Module module : modules) {
            if (module.category == category && module.addon != null) return true;
        }
        return false;
    }

    @Override
    protected void init() {
        super.init();
        lastFrameNanos = 0;
        dragPanel = null;
        layoutHome();
    }

    // ---------------------------------------------------------------- layout

    private void layoutHome() {
        if (width <= 0 || height <= 0) return;

        computeGrid();
        int[] columnY = new int[gridColumns];
        Arrays.fill(columnY, TOP_PAD);

        for (Panel panel : panels) {
            List<Module> all = modulesByCategory.getOrDefault(panel.category, List.of());
            int panelHeight = PANEL_HEADER_H + all.size() * ROW_H + PANEL_PAD_BOTTOM;
            int column = shortestColumn(columnY);
            panel.homeX = gridStartX + column * (gridPanelWidth + PANEL_GAP);
            panel.homeY = columnY[column];
            columnY[column] += panelHeight + PANEL_GAP;
        }

        targetScroll = 0;
        scroll = 0;
        updateLayout();
    }

    private void computeGrid() {
        int margin = Math.max(12, Math.min(28, width / 36));
        gridColumns = width >= 1260 ? 4 : width >= 840 ? 3 : width >= 560 ? 2 : 1;
        int usable = Math.max(120, width - margin * 2);
        gridPanelWidth = Math.max(140, Math.min(260, (usable - (gridColumns - 1) * PANEL_GAP) / gridColumns));
        int total = gridColumns * gridPanelWidth + (gridColumns - 1) * PANEL_GAP;
        gridStartX = Math.max(margin, (width - total) / 2);
    }

    private void updateLayout() {
        if (width <= 0 || height <= 0) return;
        if (gridColumns == 0) computeGrid();

        int maxBottom = TOP_PAD;
        if (isFiltering()) {
            int[] columnY = new int[gridColumns];
            Arrays.fill(columnY, TOP_PAD);

            List<Panel> ordered = new ArrayList<>(panels);
            ordered.sort(Comparator.comparingInt(panel -> panel.order));
            for (Panel panel : ordered) {
                panel.rows = rowsFor(panel);
                panel.w = gridPanelWidth;
                if (panel.rows.isEmpty()) {
                    panel.x = 0;
                    panel.y = 0;
                    panel.h = 0;
                    continue;
                }
                int column = shortestColumn(columnY);
                panel.x = gridStartX + column * (gridPanelWidth + PANEL_GAP);
                panel.y = columnY[column];
                panel.h = PANEL_HEADER_H + panel.rows.size() * ROW_H + PANEL_PAD_BOTTOM;
                columnY[column] += panel.h + PANEL_GAP;
                maxBottom = Math.max(maxBottom, columnY[column] - PANEL_GAP);
            }
        } else {
            for (Panel panel : panels) {
                panel.rows = rowsFor(panel);
                panel.w = gridPanelWidth;
                panel.x = panel.homeX;
                panel.y = panel.homeY;
                if (panel.rows.isEmpty()) {
                    panel.h = 0;
                    continue;
                }
                panel.h = PANEL_HEADER_H + (panel.expanded ? panel.rows.size() * ROW_H + PANEL_PAD_BOTTOM : 0);
                maxBottom = Math.max(maxBottom, panel.y + panel.h);
            }
        }

        contentHeight = maxBottom;
        int viewportHeight = viewportHeight();
        minScroll = Math.min(0.0, viewportHeight - contentHeight - 10.0);
        targetScroll = clamp(targetScroll, minScroll, 0.0);
        scroll = clamp(scroll, minScroll, 0.0);
    }

    private int shortestColumn(int[] columnY) {
        int best = 0;
        for (int i = 1; i < columnY.length; i++) {
            if (columnY[i] < columnY[best]) best = i;
        }
        return best;
    }

    private int viewportHeight() {
        return Math.max(40, height - HEADER_H - FOOTER_H);
    }

    private List<Module> rowsFor(Panel panel) {
        List<Module> all = modulesByCategory.getOrDefault(panel.category, List.of());
        String query = search.trim().toLowerCase(Locale.ROOT);
        String addonFilter = activeAddonFilter();
        if (query.isEmpty() && addonFilter == null) return all;

        List<Module> result = new ArrayList<>();
        for (Module module : all) {
            if (addonFilter != null && !pageName(module).equals(addonFilter)) continue;
            if (!query.isEmpty()) {
                String title = module.title.toLowerCase(Locale.ROOT);
                String name = module.name.toLowerCase(Locale.ROOT);
                if (!title.contains(query) && !name.contains(query)) continue;
            }
            result.add(module);
        }
        return result;
    }

    private boolean isFiltering() {
        return !search.trim().isEmpty() || activeAddonFilter() != null;
    }

    private String activeAddonFilter() {
        if (!addonPagesEnabled || addonIndex <= 0 || addonIndex >= addonPages.size()) return null;
        return addonPages.get(addonIndex);
    }

    private void cycleAddon(int direction) {
        if (addonPages.isEmpty()) return;
        addonIndex = Math.floorMod(addonIndex + direction, addonPages.size());
        targetScroll = 0;
        scroll = 0;
        hoverAnim.clear();
    }

    private void resetLayout() {
        panels.sort(Comparator.comparingInt(panel -> panel.order));
        for (Panel panel : panels) panel.expanded = true;
        dragPanel = null;
        hoverAnim.clear();
        layoutHome();
    }

    // ---------------------------------------------------------------- render

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        long now = System.nanoTime();
        if (lastFrameNanos == 0) lastFrameNanos = now;
        double dt = Math.min(0.1, Math.max(0.0, (now - lastFrameNanos) / 1_000_000_000.0));
        lastFrameNanos = now;
        frameDt = (float) dt;
        timeSeconds += dt;

        updateLayout();
        scroll += (targetScroll - scroll) * (1.0 - Math.exp(-dt * 18.0));
        if (Math.abs(targetScroll - scroll) < 0.01) scroll = targetScroll;

        Palette palette = new Palette(RaraGuiTheme.accentColor());
        // Let vanilla draw its blur/darkening underlay first (1.21.1 does this in
        // super.render, 1.21.11 in renderWithTooltip), then tint on top so the
        // gradient keeps its colours while the blurred world still shows through.
        super.render(context, mouseX, mouseY, delta);
        context.fillGradient(0, 0, width, height / 2, palette.bgTop, palette.bgMid);
        context.fillGradient(0, height / 2, width, height, palette.bgMid, palette.bgBottom);
        context.fillGradient(0, 0, width, 2,
            palette.gradient(0.1 + timeSeconds * 0.05, 255),
            palette.gradient(1.3 + timeSeconds * 0.05, 255));

        renderHeader(context, mouseX, mouseY, palette);
        renderPanels(context, mouseX, mouseY, palette);
        renderFooter(context, palette);
        renderTooltip(context, mouseX, mouseY, palette);
    }

    private int searchWidth() {
        return Math.max(100, Math.min(200, (int) (width * 0.28)));
    }

    private int searchX() {
        return width - 14 - searchWidth();
    }

    private int addonChipWidth() {
        return Math.max(90, Math.min(150, (int) (width * 0.24)));
    }

    private int addonChipX() {
        return searchX() - 8 - addonChipWidth();
    }

    private void renderHeader(DrawContext context, int mouseX, int mouseY, Palette palette) {
        context.drawTextWithShadow(textRenderer, Text.literal("RARA"), 16, 12, 0xFFFFFFFF);
        int guiX = 16 + textRenderer.getWidth("RARA") + 4;
        context.drawTextWithShadow(textRenderer, Text.literal("GUI"), guiX, 12, palette.tint);
        int leftLimit = (addonPagesEnabled && !addonPages.isEmpty() ? addonChipX() : searchX()) - 12;
        String subtitle = Modules.get().getActive().size() + " / " + totalModules + " modules active";
        subtitle = trimToWidth(subtitle, Math.max(24, leftLimit - 16));
        context.drawTextWithShadow(textRenderer, Text.literal(subtitle), 16, 25, 0xB8FFFFFF);

        int sx = searchX();
        int sw = searchWidth();
        int sy = FIELD_Y;
        int textY = sy + 6;
        boolean searchHover = inRect(mouseX, mouseY, sx, sy, sw, FIELD_H);

        context.fill(sx, sy, sx + sw, sy + FIELD_H, searchFocused ? 0xE61B1626 : 0xD9161320);
        outline(context, sx, sy, sw, FIELD_H,
            searchFocused ? withAlpha(palette.tint, 225) : searchHover ? withAlpha(palette.accent, 190) : 0x55FFFFFF);
        if (searchFocused) {
            context.fillGradient(sx + 1, sy + FIELD_H - 2, sx + sw - 1, sy + FIELD_H - 1,
                palette.gradient(0.4 + timeSeconds * 0.08, 255),
                palette.gradient(1.0 + timeSeconds * 0.08, 255));
        }

        if (search.isEmpty() && !searchFocused) {
            context.drawTextWithShadow(textRenderer, Text.literal("Search modules..."), sx + 7, textY, 0xFF8F899F);
        } else {
            context.enableScissor(sx + 4, sy, sx + sw - 16, sy + FIELD_H);
            context.drawTextWithShadow(textRenderer, Text.literal(search), sx + 7, textY, 0xFFFFFFFF);
            if (searchFocused && (System.currentTimeMillis() / 500L) % 2L == 0L) {
                int caretX = sx + 7 + textRenderer.getWidth(search) + 1;
                context.fill(caretX, textY - 1, caretX + 1, textY + 9, palette.tint);
            }
            context.disableScissor();
        }

        if (!search.isEmpty()) {
            int cx = sx + sw - 13;
            int cy = sy + 6;
            boolean clearHover = inRect(mouseX, mouseY, cx - 2, cy - 3, 13, 14);
            context.drawTextWithShadow(textRenderer, Text.literal("x"), cx, cy, clearHover ? 0xFFFFFFFF : 0xFFB8B2C8);
        } else if (!searchFocused) {
            String hint = "/";
            context.drawTextWithShadow(textRenderer, Text.literal(hint),
                sx + sw - 10 - textRenderer.getWidth(hint), textY, 0x807F7A90);
        }

        chipHovered = false;
        if (addonPagesEnabled && !addonPages.isEmpty()) {
            int cw = addonChipWidth();
            int cx = addonChipX();
            boolean hover = inRect(mouseX, mouseY, cx, sy, cw, FIELD_H);
            chipHovered = hover;
            context.fill(cx, sy, cx + cw, sy + FIELD_H, hover ? 0xE6221C31 : 0xD9161320);
            outline(context, cx, sy, cw, FIELD_H, hover ? withAlpha(palette.tint, 190) : 0x44FFFFFF);

            String label = addonPages.get(addonIndex);
            int arrowW = textRenderer.getWidth(">");
            String trimmed = trimToWidth(label, cw - 22 - arrowW);
            context.drawTextWithShadow(textRenderer, Text.literal(trimmed), cx + 7, textY, 0xFFF0ECF8);
            context.drawTextWithShadow(textRenderer, Text.literal(">"), cx + cw - 8 - arrowW, textY,
                hover ? 0xFFFFFFFF : 0xFFB8B2C8);
        }
    }

    private void renderPanels(DrawContext context, int mouseX, int mouseY, Palette palette) {
        hoveredModule = null;
        int viewTop = HEADER_H;
        int viewBottom = height - FOOTER_H;
        if (viewBottom <= viewTop) return;

        boolean filtering = isFiltering();
        boolean inViewport = mouseY >= viewTop && mouseY < viewBottom;
        context.enableScissor(0, viewTop, width, viewBottom);

        for (Panel panel : panels) {
            if (panel.h <= 0 || panel.rows.isEmpty()) continue;

            int px = panel.x;
            int py = viewTop + (int) Math.round(scroll) + panel.y;
            int pw = panel.w;
            int ph = panel.h;
            if (py + ph < viewTop || py > viewBottom) continue;

            boolean expandedView = filtering || panel.expanded;
            boolean headerHover = inViewport && inRect(mouseX, mouseY, px, py, pw, PANEL_HEADER_H);

            // Drop shadow, body, border.
            context.fill(px + 2, py + 3, px + pw + 2, py + ph + 3, 0x38000000);
            if (expandedView) {
                context.fill(px, py + PANEL_HEADER_H, px + pw, py + ph, palette.panelBody);
                context.fillGradient(px + 1, Math.max(py + PANEL_HEADER_H, py + ph - 18), px + pw - 1, py + ph - 1,
                    0x00000000, 0x28000000);
            }
            outline(context, px, py, pw, ph, withAlpha(palette.accent, headerHover ? 205 : 125));

            // Header.
            context.fill(px + 1, py + 1, px + pw - 1, py + PANEL_HEADER_H,
                headerHover ? palette.panelHeaderHover : palette.panelHeader);
            int stripLeft = palette.gradient(panel.y * 0.006 + timeSeconds * 0.05, 255);
            int stripRight = palette.gradient(panel.y * 0.006 + 0.42 + timeSeconds * 0.05, 255);
            context.fillGradient(px + 1, py + 1, px + pw - 1, py + 4, stripLeft, stripRight);
            context.fill(px + 1, py + PANEL_HEADER_H - 1, px + pw - 1, py + PANEL_HEADER_H, 0x30FFFFFF);

            context.drawTextWithShadow(textRenderer, Text.literal(expandedView ? "-" : "+"), px + 8, py + 9, 0xFFD8D2E8);
            context.drawTextWithShadow(textRenderer, Text.literal(trimToWidth(panel.category.name, pw - 62)),
                px + 20, py + 9, 0xFFFFFFFF);

            int activeCount = 0;
            for (Module module : panel.rows) {
                if (module.isActive()) activeCount++;
            }
            String count = activeCount > 0 ? activeCount + "/" + panel.rows.size() : String.valueOf(panel.rows.size());
            int countW = textRenderer.getWidth(count);
            context.drawTextWithShadow(textRenderer, Text.literal(count), px + pw - 8 - countW, py + 9,
                activeCount > 0 ? 0xFFFFFFFF : 0xFFA9A3B8);
            if (activeCount > 0) {
                int dotX = px + pw - 8 - countW - 9;
                context.fill(dotX, py + 11, dotX + 4, py + 15, stripLeft);
            }

            if (!expandedView) continue;

            int rowX = px + 4;
            int rowW = pw - 8;
            int rowStartY = py + PANEL_HEADER_H;
            int maxLabelWidth = Math.max(20, rowW - 24);

            for (int i = 0; i < panel.rows.size(); i++) {
                Module module = panel.rows.get(i);
                int ry = rowStartY + i * ROW_H;
                int rh = ROW_H - 2;
                boolean rowHover = inViewport && inRect(mouseX, mouseY, rowX, ry, rowW, rh);

                float anim = hoverAnim.getOrDefault(module, 0.0F);
                anim += ((rowHover ? 1.0F : 0.0F) - anim) * Math.min(1.0F, frameDt * 16.0F);
                hoverAnim.put(module, anim);
                if (rowHover) hoveredModule = module;

                boolean active = module.isActive();
                if (active) {
                    double gradientPos = panel.y * 0.0042 + i * ROW_H * 0.0042 + timeSeconds * 0.05;
                    int alpha = rowHover ? 236 : 208;
                    context.fillGradient(rowX, ry, rowX + rowW, ry + rh,
                        palette.gradient(gradientPos, alpha),
                        palette.gradient(gradientPos + 0.36, alpha));
                    if (rowHover) context.fill(rowX, ry, rowX + rowW, ry + rh, 0x18FFFFFF);
                } else {
                    if ((i & 1) == 1) context.fill(rowX, ry, rowX + rowW, ry + rh, 0x08FFFFFF);
                    if (anim > 0.01F) {
                        int alpha = Math.round(0x56 * Math.min(1.0F, anim));
                        context.fillGradient(rowX, ry, rowX + rowW, ry + rh,
                            withAlpha(palette.accent, Math.round(alpha * 0.72F)),
                            withAlpha(palette.tint, alpha));
                    }
                }

                int slide = Math.round(anim);
                int textY = ry + (rh - 8) / 2 - slide;
                context.drawTextWithShadow(textRenderer, Text.literal(trimToWidth(module.title, maxLabelWidth)),
                    rowX + 8, textY, active ? 0xFFFFFFFF : 0xFFF0ECF8);

                if (active) {
                    context.fill(rowX + rowW - 10, ry + (rh - 4) / 2, rowX + rowW - 6, ry + (rh - 4) / 2 + 4,
                        0xE6FFFFFF);
                } else if (anim > 0.05F) {
                    int alpha = Math.min(255, Math.round(190 * anim));
                    String chevron = ">";
                    context.drawTextWithShadow(textRenderer, Text.literal(chevron),
                        rowX + rowW - 8 - textRenderer.getWidth(chevron), textY,
                        withAlpha(0xF0ECF8, alpha));
                }
            }
        }

        context.disableScissor();
    }

    private void renderFooter(DrawContext context, Palette palette) {
        int y0 = height - FOOTER_H;
        context.fillGradient(0, y0, width, height, 0x40000000, 0x9905040A);
        context.fill(0, y0, width, y0 + 1, 0x22FFFFFF);

        String left = width < 560
            ? "LMB toggle | RMB settings | / search"
            : "LMB toggle | RMB settings | Drag header | / search";
        String right = width >= 560 ? "Shift+F1 reset layout" : "";
        int ty = y0 + 7;
        int rightW = right.isEmpty() ? 0 : textRenderer.getWidth(right);
        if (!right.isEmpty()) {
            context.drawTextWithShadow(textRenderer, Text.literal(right), width - 12 - rightW, ty, 0xB8FFFFFF);
        }
        int leftLimit = width - 12 - rightW - (right.isEmpty() ? 0 : 12);
        if (leftLimit > 20) {
            context.enableScissor(0, y0, leftLimit, height);
            context.drawTextWithShadow(textRenderer, Text.literal(left), 12, ty, 0xC8FFFFFF);
            context.disableScissor();
        }
    }

    private void renderTooltip(DrawContext context, int mouseX, int mouseY, Palette palette) {
        String title = null;
        String description = null;

        if (hoveredModule != null) {
            title = hoveredModule.title;
            description = hoveredModule.description;
        } else if (chipHovered) {
            title = "Addon filter";
            description = "Click to cycle addon pages, right-click to go back. Currently showing: "
                + addonPages.get(addonIndex) + ".";
        }
        if (title == null) return;

        int maxTextWidth = Math.max(90, Math.min(230, width - 48));
        List<String> lines = wrapText(description, maxTextWidth);
        int titleWidth = textRenderer.getWidth(title);
        int descWidth = 0;
        for (String line : lines) descWidth = Math.max(descWidth, textRenderer.getWidth(line));
        int innerWidth = Math.max(titleWidth, descWidth);
        int boxWidth = innerWidth + 22;
        int boxHeight = 12 + (lines.isEmpty() ? 0 : lines.size() * 10 + 4) + 8;

        int x = mouseX + 14;
        int y = mouseY + 12;
        if (x + boxWidth > width - 6) x = mouseX - boxWidth - 10;
        if (y + boxHeight > height - 6) y = height - boxHeight - 6;
        x = Math.max(6, x);
        y = Math.max(6, y);

        context.fill(x + 2, y + 2, x + boxWidth + 2, y + boxHeight + 2, 0x55000000);
        context.fill(x, y, x + boxWidth, y + boxHeight, 0xF014101E);
        context.fillGradient(x, y, x + 3, y + boxHeight,
            palette.gradient(timeSeconds * 0.08, 255),
            palette.gradient(0.6 + timeSeconds * 0.08, 255));
        outline(context, x, y, boxWidth, boxHeight, withAlpha(palette.accent, 155));
        context.drawTextWithShadow(textRenderer, Text.literal(title), x + 11, y + 7, 0xFFFFFFFF);

        int lineY = y + 7 + 12;
        for (String line : lines) {
            context.drawTextWithShadow(textRenderer, Text.literal(line), x + 11, lineY, 0xFFC9C3D8);
            lineY += 10;
        }
    }

    // ---------------------------------------------------------------- input

    //? if >=1.21.6 {
    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        return handleMouseClicked(click.x(), click.y(), click.button());
    }
    //?} else {
    /*@Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return handleMouseClicked(mouseX, mouseY, button);
    }
    *///?}

    private boolean handleMouseClicked(double xPos, double yPos, int button) {
        int mx = (int) Math.floor(xPos);
        int my = (int) Math.floor(yPos);
        updateLayout();

        int sx = searchX();
        int sw = searchWidth();
        if (button == 0 && inRect(mx, my, sx, FIELD_Y, sw, FIELD_H)) {
            if (!search.isEmpty() && mx >= sx + sw - 16) {
                search = "";
                searchFocused = true;
                targetScroll = 0;
                scroll = 0;
                hoverAnim.clear();
            } else {
                searchFocused = true;
            }
            return true;
        }

        if (addonPagesEnabled && (button == 0 || button == 1)
            && inRect(mx, my, addonChipX(), FIELD_Y, addonChipWidth(), FIELD_H)) {
            cycleAddon(button == 1 ? -1 : 1);
            return true;
        }

        searchFocused = false;
        if (my < HEADER_H || my >= height - FOOTER_H) return false;

        boolean filtering = isFiltering();
        Panel hit = null;
        int hitPx = 0;
        int hitPy = 0;
        for (int i = panels.size() - 1; i >= 0; i--) {
            Panel panel = panels.get(i);
            if (panel.h <= 0 || panel.rows.isEmpty()) continue;
            int px = panel.x;
            int py = HEADER_H + (int) Math.round(scroll) + panel.y;
            if (inRect(mx, my, px, py, panel.w, panel.h)) {
                hit = panel;
                hitPx = px;
                hitPy = py;
                break;
            }
        }
        if (hit == null) return false;

        if (my < hitPy + PANEL_HEADER_H) {
            if (button == 1) {
                if (!filtering) hit.expanded = !hit.expanded;
                return true;
            }
            if (button == 0 && !filtering) {
                dragPanel = hit;
                dragOffsetX = xPos - hitPx;
                dragOffsetY = yPos - hitPy;
                dragStartX = xPos;
                dragStartY = yPos;
                dragMoved = false;
                panels.remove(hit);
                panels.add(hit);
            }
            return true;
        }

        boolean expandedView = filtering || hit.expanded;
        if (!expandedView) return true;

        int rowX = hitPx + 4;
        int rowW = hit.w - 8;
        int rowStartY = hitPy + PANEL_HEADER_H;
        if (mx < rowX || mx >= rowX + rowW || my < rowStartY) return true;

        int index = (my - rowStartY) / ROW_H;
        if (index < 0 || index >= hit.rows.size() || my >= rowStartY + hit.rows.size() * ROW_H) return true;

        Module module = hit.rows.get(index);
        if (button == 0) {
            module.toggle();
        } else if (button == 1) {
            client.setScreen(GuiThemes.get().moduleScreen(module));
        }
        return true;
    }

    //? if >=1.21.6 {
    @Override
    public boolean mouseReleased(Click click) {
        return handleMouseReleased(click.x(), click.y(), click.button());
    }
    //?} else {
    /*@Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        return handleMouseReleased(mouseX, mouseY, button);
    }
    *///?}

    private boolean handleMouseReleased(double xPos, double yPos, int button) {
        if (dragPanel == null || button != 0) return false;
        Panel panel = dragPanel;
        dragPanel = null;
        if (!dragMoved) panel.expanded = !panel.expanded;
        return true;
    }

    //? if >=1.21.6 {
    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        return handleMouseDragged(click.x(), click.y(), click.button());
    }
    //?} else {
    /*@Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        return handleMouseDragged(mouseX, mouseY, button);
    }
    *///?}

    private boolean handleMouseDragged(double xPos, double yPos, int button) {
        if (dragPanel == null || button != 0) return false;
        if (Math.abs(xPos - dragStartX) > 3.0 || Math.abs(yPos - dragStartY) > 3.0) dragMoved = true;
        if (!dragMoved) return true;

        int newX = (int) Math.round(xPos - dragOffsetX);
        int newY = (int) Math.round(yPos - HEADER_H - scroll - dragOffsetY);
        newX = Math.max(0, Math.min(Math.max(0, width - dragPanel.w), newX));
        newY = Math.max(0, newY);
        dragPanel.homeX = newX;
        dragPanel.homeY = newY;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        updateLayout();
        if (mouseY >= HEADER_H && mouseY < height - FOOTER_H && mouseX >= 0 && mouseX <= width) {
            if (minScroll < 0.0) {
                targetScroll = clamp(targetScroll - vertical * 36.0, minScroll, 0.0);
            }
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
    }

    //? if >=1.21.6 {
    @Override
    public boolean keyPressed(KeyInput input) {
        return handleKeyPressed(input.key(), input.modifiers());
    }
    //?} else {
    /*@Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return handleKeyPressed(keyCode, modifiers);
    }
    *///?}

    private boolean handleKeyPressed(int key, int modifiers) {
        boolean shift = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;
        if (key == GLFW.GLFW_KEY_F1 && shift) {
            resetLayout();
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            client.setScreen(null);
            return true;
        }

        if (key != GLFW.GLFW_KEY_SLASH) justFocusedBySlash = false;

        if (searchFocused) {
            if (key == GLFW.GLFW_KEY_BACKSPACE) {
                if (!search.isEmpty()) {
                    search = search.substring(0, search.offsetByCodePoints(search.length(), -1));
                    targetScroll = 0;
                    scroll = 0;
                }
                return true;
            }
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                searchFocused = false;
                return true;
            }
            return false;
        }

        if (key == GLFW.GLFW_KEY_SLASH) {
            searchFocused = true;
            justFocusedBySlash = true;
            return true;
        }
        return false;
    }

    //? if >=1.21.6 {
    @Override
    public boolean charTyped(CharInput input) {
        if (!searchFocused) return false;
        boolean swallowSlash = justFocusedBySlash;
        justFocusedBySlash = false;
        if (!input.isValidChar()) return false;
        String value = input.asString();
        if (swallowSlash && "/".equals(value)) return true;
        return handleCharTyped(value);
    }
    //?} else {
    /*@Override
    public boolean charTyped(char chr, int modifiers) {
        if (!searchFocused) return false;
        boolean swallowSlash = justFocusedBySlash;
        justFocusedBySlash = false;
        if (Character.isISOControl(chr)) return false;
        String value = String.valueOf(chr);
        if (swallowSlash && "/".equals(value)) return true;
        return handleCharTyped(value);
    }
    *///?}

    private boolean handleCharTyped(String value) {
        if (!searchFocused || value.isEmpty()) return false;
        if (value.chars().anyMatch(Character::isISOControl)) return false;
        if (search.codePointCount(0, search.length()) >= MAX_SEARCH) return true;
        search += value;
        targetScroll = 0;
        scroll = 0;
        return true;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    // ---------------------------------------------------------------- helpers

    private static String pageName(Module module) {
        return module.addon == null || module.addon.name == null ? "Minecraft" : module.addon.name;
    }

    private static boolean inRect(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int withAlpha(int argb, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (argb & 0x00FFFFFF);
    }

    private static void outline(DrawContext context, int x, int y, int w, int h, int color) {
        context.fill(x, y, x + w, y + 1, color);
        context.fill(x, y + h - 1, x + w, y + h, color);
        context.fill(x, y + 1, x + 1, y + h - 1, color);
        context.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    private static int mixRgb(int a, int b, float t) {
        t = Math.max(0.0F, Math.min(1.0F, t));
        int r = Math.round(((a >> 16) & 0xFF) * (1.0F - t) + ((b >> 16) & 0xFF) * t);
        int g = Math.round(((a >> 8) & 0xFF) * (1.0F - t) + ((b >> 8) & 0xFF) * t);
        int bl = Math.round((a & 0xFF) * (1.0F - t) + (b & 0xFF) * t);
        return (r << 16) | (g << 8) | bl;
    }

    private String trimToWidth(String value, int maxWidth) {
        if (value == null || value.isEmpty() || maxWidth <= 0) return "";
        if (textRenderer.getWidth(value) <= maxWidth) return value;
        String suffix = "...";
        int suffixWidth = textRenderer.getWidth(suffix);
        if (suffixWidth >= maxWidth) return value.substring(0, 1);
        String cut = value;
        while (cut.length() > 1 && textRenderer.getWidth(cut) + suffixWidth > maxWidth) {
            cut = cut.substring(0, cut.offsetByCodePoints(cut.length(), -1));
        }
        return cut + suffix;
    }

    private List<String> wrapText(String value, int maxWidth) {
        List<String> lines = new ArrayList<>();
        if (value == null) return lines;
        String normalized = value.replace('\n', ' ').trim();
        if (normalized.isEmpty()) return lines;

        StringBuilder line = new StringBuilder();
        for (String word : normalized.split("\\s+")) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (textRenderer.getWidth(candidate) <= maxWidth) {
                line.setLength(0);
                line.append(candidate);
                continue;
            }
            if (line.length() > 0) {
                lines.add(line.toString());
                line.setLength(0);
            }
            String rest = word;
            while (textRenderer.getWidth(rest) > maxWidth && rest.length() > 1) {
                int cut = rest.length();
                while (cut > 1 && textRenderer.getWidth(rest.substring(0, cut)) > maxWidth) cut--;
                lines.add(rest.substring(0, cut));
                rest = rest.substring(cut);
            }
            line.append(rest);
        }
        if (line.length() > 0) lines.add(line.toString());

        if (lines.size() > 6) {
            lines = new ArrayList<>(lines.subList(0, 6));
            lines.set(5, trimToWidth(lines.get(5) + "...", maxWidth));
        }
        return lines;
    }

    private static final class Panel {
        final Category category;
        final int order;
        boolean expanded = true;
        int homeX;
        int homeY;
        int x;
        int y;
        int w;
        int h;
        List<Module> rows = List.of();

        Panel(Category category, int order) {
            this.category = category;
            this.order = order;
        }
    }

    /** Accent-derived colour scheme: dark backdrop plus a looping pastel Astolfo-style gradient. */
    private static final class Palette {
        final int accent;
        final int tint;
        final int bgTop;
        final int bgMid;
        final int bgBottom;
        final int panelBody;
        final int panelHeader;
        final int panelHeaderHover;
        final int[] stops;

        Palette(int accentArgb) {
            int accent = accentArgb | 0xFF000000;
            this.accent = accent;
            this.tint = 0xFF000000 | mixRgb(accent, 0xFFFFFF, 0.34F);

            bgTop = withAlpha(0xFF000000 | mixRgb(0x0B0911, accent, 0.10F), 0x9A);
            bgMid = withAlpha(0xFF000000 | mixRgb(0x15111F, accent, 0.15F), 0xCE);
            bgBottom = withAlpha(0xFF000000 | mixRgb(0x07060B, accent, 0.04F), 0xEE);

            panelBody = withAlpha(0xFF000000 | mixRgb(0x17131F, accent, 0.07F), 0xE8);
            panelHeader = withAlpha(0xFF000000 | mixRgb(0x231D31, accent, 0.15F), 0xF2);
            panelHeaderHover = withAlpha(0xFF000000 | mixRgb(0x2E2740, accent, 0.22F), 0xF6);

            float[] hsb = Color.RGBtoHSB((accent >> 16) & 0xFF, (accent >> 8) & 0xFF, accent & 0xFF, null);
            int blueSide = Color.HSBtoRGB(hsb[0] - 0.16F, hsb[1] * 0.70F, Math.min(1.0F, hsb[2] * 1.05F + 0.18F));
            int pinkSide = Color.HSBtoRGB(hsb[0] + 0.13F, hsb[1] * 0.85F, Math.min(1.0F, hsb[2] + 0.10F));
            stops = new int[] {
                blueSide,
                mixRgb(accent, 0xFFFFFF, 0.32F),
                accent,
                pinkSide
            };
        }

        int gradient(double position, int alpha) {
            double p = position % 4.0;
            if (p < 0.0) p += 4.0;
            int index = (int) p;
            float fraction = (float) (p - index);
            return withAlpha(mixRgb(stops[index], stops[(index + 1) & 3], fraction), alpha);
        }
    }
}
