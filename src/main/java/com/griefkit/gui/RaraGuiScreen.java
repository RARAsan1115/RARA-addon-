package com.griefkit.gui;

import com.griefkit.modules.ClickGuiPlus;
import meteordevelopment.meteorclient.gui.GuiThemes;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
//? if >=1.21.6 {
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
//?}
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class RaraGuiScreen extends Screen {
    private static final int PANEL_MAX_WIDTH = 760;
    private static final int PANEL_MAX_HEIGHT = 520;
    private static final int SIDEBAR_WIDTH = 142;
    private static final int HEADER_HEIGHT = 52;
    private static final int ROW_HEIGHT = 34;

    private final List<Category> categories = new ArrayList<>();
    private Category selectedCategory;
    private String search = "";
    private int scroll;
    private int page;
    private boolean searchFocused;

    public RaraGuiScreen() {
        super(Text.literal("RARA GUI"));
        List<Module> modules = new ArrayList<>(Modules.get().getAll());
        for (Category category : Modules.loopCategories()) {
            if (modules.stream().anyMatch(module -> module.category == category)) categories.add(category);
        }
        selectedCategory = categories.isEmpty() ? null : categories.getFirst();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int accent = ClickGuiPlus.accentColor();
        context.fill(0, 0, width, height, 0xC90B0A0F);

        int panelWidth = Math.min(PANEL_MAX_WIDTH, Math.max(320, width - 32));
        int panelHeight = Math.min(PANEL_MAX_HEIGHT, Math.max(220, height - 32));
        int panelX = (width - panelWidth) / 2;
        int panelY = (height - panelHeight) / 2;
        int contentX = panelX + SIDEBAR_WIDTH;
        int contentWidth = panelWidth - SIDEBAR_WIDTH;

        context.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xEF15131A);
        context.fill(panelX, panelY, panelX + panelWidth, panelY + 2, accent);
        context.fill(panelX, panelY + HEADER_HEIGHT, panelX + panelWidth, panelY + HEADER_HEIGHT + 1, 0x665A5368);
        context.fill(contentX, panelY + HEADER_HEIGHT, contentX + 1, panelY + panelHeight, 0x665A5368);

        context.drawTextWithShadow(textRenderer, Text.literal("RARA GUI"), panelX + 16, panelY + 14, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, Text.literal("Modules"), panelX + 16, panelY + 30, 0xFFB4B0BE);

        int searchWidth = Math.min(220, contentWidth - 28);
        int searchX = panelX + panelWidth - searchWidth - 14;
        int searchY = panelY + 13;
        boolean searchHover = mouseX >= searchX && mouseX < searchX + searchWidth && mouseY >= searchY && mouseY < searchY + 22;
        context.fill(searchX, searchY, searchX + searchWidth, searchY + 22, searchFocused ? 0xFF292431 : searchHover ? 0xFF24212B : 0xFF1E1B23);
        context.fill(searchX, searchY + 21, searchX + searchWidth, searchY + 22, searchFocused ? accent : 0xFF4A4551);
        String query = search.isEmpty() ? "Search modules..." : search;
        context.drawTextWithShadow(textRenderer, Text.literal(query), searchX + 8, searchY + 7, search.isEmpty() ? 0xFF8F8997 : 0xFFFFFFFF);

        renderCategories(context, panelX, panelY, mouseX, mouseY, accent);
        renderPage(context, panelX, panelY, panelWidth, mouseX, mouseY);
        renderModules(context, panelX, panelY, panelWidth, panelHeight, mouseX, mouseY, accent);
        super.render(context, mouseX, mouseY, delta);
    }

    private void renderPage(DrawContext context, int panelX, int panelY, int panelWidth, int mouseX, int mouseY) {
        if (!clickGui().usesAddonPages()) return;
        List<String> pages = pages();
        page = Math.max(0, Math.min(page, pages.size() - 1));
        int centerX = panelX + SIDEBAR_WIDTH + (panelWidth - SIDEBAR_WIDTH) / 2;
        int y = panelY + HEADER_HEIGHT + 5;
        boolean previousHover = mouseX >= centerX - 92 && mouseX < centerX - 70 && mouseY >= y && mouseY < y + 22;
        boolean nextHover = mouseX >= centerX + 70 && mouseX < centerX + 92 && mouseY >= y && mouseY < y + 22;
        context.fill(centerX - 92, y, centerX - 70, y + 22, previousHover ? 0xFF302B38 : 0xFF211F27);
        context.fill(centerX + 70, y, centerX + 92, y + 22, nextHover ? 0xFF302B38 : 0xFF211F27);
        context.drawTextWithShadow(textRenderer, Text.literal("<"), centerX - 84, y + 7, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, Text.literal(">"), centerX + 78, y + 7, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, Text.literal(pages.get(page)), centerX - textRenderer.getWidth(pages.get(page)) / 2, y + 7, 0xFFFFFFFF);
    }

    private void renderCategories(DrawContext context, int panelX, int panelY, int mouseX, int mouseY, int accent) {
        int x = panelX + 8;
        int y = panelY + HEADER_HEIGHT + 10;
        for (Category category : categories) {
            boolean selected = category == selectedCategory;
            boolean hovered = mouseX >= x && mouseX < x + SIDEBAR_WIDTH - 16
                && mouseY >= y && mouseY < y + 25;
            if (selected) context.fill(x, y, x + SIDEBAR_WIDTH - 16, y + 25, (accent & 0x00FFFFFF) | 0x44000000);
            else if (hovered) context.fill(x, y, x + SIDEBAR_WIDTH - 16, y + 25, 0x33FFFFFF);
            if (selected) context.fill(x, y, x + 2, y + 25, accent);
            context.drawTextWithShadow(textRenderer, Text.literal(category.name), x + 9, y + 8, selected ? 0xFFFFFFFF : 0xFFB4B0BE);
            y += 29;
        }
    }

    private void renderModules(DrawContext context, int panelX, int panelY, int panelWidth, int panelHeight, int mouseX, int mouseY, int accent) {
        int left = panelX + SIDEBAR_WIDTH + 12;
        int right = panelX + panelWidth - 14;
        int top = panelY + HEADER_HEIGHT + (clickGui().usesAddonPages() ? 37 : 12);
        int bottom = panelY + panelHeight - 14;
        int rowCount = Math.max(1, (bottom - top) / ROW_HEIGHT);
        List<Module> modules = visibleModules();
        scroll = Math.max(0, Math.min(scroll, Math.max(0, modules.size() - rowCount)));

        if (modules.isEmpty()) {
            context.drawTextWithShadow(textRenderer, Text.literal("No modules found"), left, top + 8, 0xFFB4B0BE);
            return;
        }

        int end = Math.min(modules.size(), scroll + rowCount);
        for (int i = scroll; i < end; i++) {
            Module module = modules.get(i);
            int y = top + (i - scroll) * ROW_HEIGHT;
            boolean hovered = mouseX >= left && mouseX < right && mouseY >= y && mouseY < y + ROW_HEIGHT - 3;
            int background = module.isActive() ? withAlpha(shade(accent, 0.66f), hovered ? 0xE8 : 0xD8) : hovered ? 0xFF292631 : 0xFF211F27;
            context.fill(left, y, right, y + ROW_HEIGHT - 3, background);
            context.fill(left, y, left + 2, y + ROW_HEIGHT - 3, module.isActive() ? accent : 0xFF514B58);
            context.drawTextWithShadow(textRenderer, Text.literal(module.title), left + 10, y + 6, 0xFFFFFFFF);
            context.drawTextWithShadow(textRenderer, Text.literal(module.name), left + 10, y + 19, 0xFFB4B0BE);
        }
    }

    private List<Module> visibleModules() {
        if (selectedCategory == null) return List.of();
        String query = search.toLowerCase(Locale.ROOT).trim();
        boolean filterPage = clickGui().usesAddonPages() && page > 0;
        List<String> pages = filterPage ? pages() : List.of();
        String selectedPage = filterPage ? pages.get(Math.min(page, pages.size() - 1)) : "";
        return Modules.get().getAll().stream()
            .filter(module -> module.category == selectedCategory)
            .filter(module -> !filterPage || pageName(module).equals(selectedPage))
            .filter(module -> query.isEmpty()
                || module.title.toLowerCase(Locale.ROOT).contains(query)
                || module.name.toLowerCase(Locale.ROOT).contains(query))
            .sorted(Comparator.comparing(module -> module.title.toLowerCase(Locale.ROOT)))
            .toList();
    }

    private List<String> pages() {
        List<String> names = Modules.get().getAll().stream()
            .map(RaraGuiScreen::pageName)
            .distinct()
            .sorted(String.CASE_INSENSITIVE_ORDER)
            .toList();
        List<String> result = new ArrayList<>();
        result.add("All Addons");
        result.addAll(names);
        return result;
    }

    private static String pageName(Module module) {
        return module.addon == null || module.addon.name == null ? "Minecraft" : module.addon.name;
    }

    private static ClickGuiPlus clickGui() {
        return Modules.get().get(ClickGuiPlus.class);
    }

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
        int mouseX = (int) xPos;
        int mouseY = (int) yPos;
        int panelWidth = Math.min(PANEL_MAX_WIDTH, Math.max(320, width - 32));
        int panelHeight = Math.min(PANEL_MAX_HEIGHT, Math.max(220, height - 32));
        int panelX = (width - panelWidth) / 2;
        int panelY = (height - panelHeight) / 2;
        int contentX = panelX + SIDEBAR_WIDTH;
        int searchWidth = Math.min(220, panelWidth - SIDEBAR_WIDTH - 28);
        int searchX = panelX + panelWidth - searchWidth - 14;
        int searchY = panelY + 13;

        if (button == 0 && mouseX >= searchX && mouseX < searchX + searchWidth && mouseY >= searchY && mouseY < searchY + 22) {
            searchFocused = true;
            return true;
        }
        searchFocused = false;

        if (button == 0 && clickGui().usesAddonPages()) {
            List<String> pages = pages();
            int centerX = panelX + SIDEBAR_WIDTH + (panelWidth - SIDEBAR_WIDTH) / 2;
            int pageY = panelY + HEADER_HEIGHT + 5;
            if (mouseY >= pageY && mouseY < pageY + 22 && mouseX >= centerX - 92 && mouseX < centerX - 70) {
                page = Math.floorMod(page - 1, pages.size());
                scroll = 0;
                return true;
            }
            if (mouseY >= pageY && mouseY < pageY + 22 && mouseX >= centerX + 70 && mouseX < centerX + 92) {
                page = Math.floorMod(page + 1, pages.size());
                scroll = 0;
                return true;
            }
        }

        int categoryX = panelX + 8;
        int categoryY = panelY + HEADER_HEIGHT + 10;
        for (Category category : categories) {
            if (button == 0 && mouseX >= categoryX && mouseX < categoryX + SIDEBAR_WIDTH - 16
                && mouseY >= categoryY && mouseY < categoryY + 25) {
                selectedCategory = category;
                scroll = 0;
                return true;
            }
            categoryY += 29;
        }

        int listTop = panelY + HEADER_HEIGHT + (clickGui().usesAddonPages() ? 37 : 12);
        if (mouseX >= contentX && mouseX < panelX + panelWidth - 14
            && mouseY >= listTop && mouseY < panelY + panelHeight - 14) {
            int rowCount = Math.max(1, (panelHeight - (listTop - panelY) - 14) / ROW_HEIGHT);
            int index = scroll + (mouseY - listTop) / ROW_HEIGHT;
            List<Module> modules = visibleModules();
            if ((mouseY - listTop) % ROW_HEIGHT >= ROW_HEIGHT - 3) return true;
            if (index >= 0 && index < modules.size() && index < scroll + rowCount) {
                Module module = modules.get(index);
                if (button == 0) {
                    module.toggle();
                    return true;
                }
                if (button == 1) {
                    client.setScreen(GuiThemes.get().moduleScreen(module));
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        int panelHeight = Math.min(PANEL_MAX_HEIGHT, Math.max(220, height - 32));
        int panelY = (height - panelHeight) / 2;
        int listTop = panelY + HEADER_HEIGHT + (clickGui().usesAddonPages() ? 37 : 12);
        if (mouseY >= listTop && mouseY <= panelY + panelHeight - 14) {
            int rowCount = Math.max(1, (panelHeight - (listTop - panelY) - 14) / ROW_HEIGHT);
            int maxScroll = Math.max(0, visibleModules().size() - rowCount);
            scroll = Math.max(0, Math.min(maxScroll, scroll - (int) Math.signum(vertical) * 3));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
    }

    //? if >=1.21.6 {
    @Override
    public boolean keyPressed(KeyInput input) {
        return handleKeyPressed(input.key());
    }
    //?} else {
    /*@Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return handleKeyPressed(keyCode);
    }
    *///?}

    private boolean handleKeyPressed(int key) {
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            client.setScreen(null);
            return true;
        }
        if (searchFocused) {
            if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
                search = search.substring(0, search.offsetByCodePoints(search.length(), -1));
                scroll = 0;
                return true;
            }
            if (key == GLFW.GLFW_KEY_ENTER) {
                searchFocused = false;
                return true;
            }
        } else if (key == GLFW.GLFW_KEY_SLASH) {
            searchFocused = true;
            return true;
        }
        return false;
    }

    //? if >=1.21.6 {
    @Override
    public boolean charTyped(CharInput input) {
        if (searchFocused && input.isValidChar()) {
            return handleCharTyped(input.asString());
        }
        return false;
    }
    //?} else {
    /*@Override
    public boolean charTyped(char chr, int modifiers) {
        if (Character.isISOControl(chr)) return false;
        return handleCharTyped(String.valueOf(chr));
    }
    *///?}

    private boolean handleCharTyped(String value) {
        if (searchFocused && !value.isEmpty()) {
            search += value;
            scroll = 0;
            return true;
        }
        return false;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static int shade(int color, float factor) {
        int red = Math.round(((color >> 16) & 0xFF) * factor);
        int green = Math.round(((color >> 8) & 0xFF) * factor);
        int blue = Math.round((color & 0xFF) * factor);
        return 0xFF000000 | red << 16 | green << 8 | blue;
    }

    private static int withAlpha(int color, int alpha) {
        return alpha << 24 | color & 0xFFFFFF;
    }
}
