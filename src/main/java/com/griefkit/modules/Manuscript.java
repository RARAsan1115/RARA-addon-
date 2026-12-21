/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.world.TickEvent$Post
 *  meteordevelopment.meteorclient.gui.GuiTheme
 *  meteordevelopment.meteorclient.gui.widgets.WWidget
 *  meteordevelopment.meteorclient.gui.widgets.containers.WHorizontalList
 *  meteordevelopment.meteorclient.gui.widgets.pressable.WButton
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.EnumSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.settings.StringSetting$Builder
 *  meteordevelopment.meteorclient.systems.modules.Module
 *  meteordevelopment.meteorclient.utils.player.ChatUtils
 *  meteordevelopment.orbit.EventHandler
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.gui.screen.ingame.BookEditScreen
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.Items
 *  net.minecraft.network.packet.Packet
 *  net.minecraft.network.packet.c2s.play.BookUpdateC2SPacket
 *  net.minecraft.util.Hand
 */
package com.griefkit.modules;

import com.griefkit.modules.ManuscriptScreenCompat;
import com.griefkit.utils.MinecraftCompat;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WHorizontalList;
import meteordevelopment.meteorclient.gui.widgets.pressable.WButton;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.orbit.EventHandler;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.BookUpdateC2SPacket;
import net.minecraft.util.Hand;

public class Manuscript
extends Module {
    private final SettingGroup sgGeneral;
    private final SettingGroup sgContent;
    private final SettingGroup sgStyle;
    private final Setting<MaxPages> maxPages;
    private final Setting<Integer> charsPerPage;
    private final Setting<Boolean> stopAtTitleScreen;
    private final Setting<String> defaultTitlePrep;
    private final Setting<Boolean> autoTriggerOnOpen;
    private final Setting<ContentSource> contentSource;
    private final Setting<String> customText;
    private final Setting<Boolean> repeatCustomText;
    private final Setting<SymbolPreset> symbolPreset;
    private final Setting<String> customSymbols;
    private final Setting<String> fileName;
    private final Setting<ColorMode> colorMode;
    private final Setting<BookColor> customColor;
    private final Setting<TextScale> textScale;
    private final Setting<Boolean> boldText;
    private final Setting<Boolean> italicText;
    private final Setting<Boolean> obfuscatedText;
    private boolean hasFilledCurrentScreen;

    public Manuscript() {
        super(Categories.Misc, "signbook", "Fills writable books with custom text, symbols, and styling, with an optional signing screen.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.sgContent = this.settings.createGroup("Content & Symbols");
        this.sgStyle = this.settings.createGroup("Color & Scale");
        this.maxPages = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("max-pages")).description("Maximum number of pages to fill before stopping at the title screen.")).defaultValue(MaxPages.Pages_50)).build());
        this.charsPerPage = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("chars-per-page")).description("Maximum characters per page (Vanilla book GUI fits ~256 chars, packet allows up to 1024).")).defaultValue(256)).min(32).sliderMax(1024).build());
        this.stopAtTitleScreen = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("stop-at-title-screen")).description("Fills all pages and switches the open Book GUI directly to the 'Enter Book Title' signing screen.")).defaultValue(true)).build());
        this.defaultTitlePrep = this.sgGeneral.add((Setting)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)new StringSetting.Builder().name("pre-fill-title")).description("Pre-fills the title box on the signing screen without finalizing the signature.")).defaultValue("Tim Manuscript")).visible(() -> this.stopAtTitleScreen.get())).build());
        this.autoTriggerOnOpen = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("fill-on-book-open")).description("Automatically fills the book when you open a Writable Book GUI.")).defaultValue(true)).build());
        this.contentSource = this.sgContent.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("content-source")).description("Where to pull the manuscript text or symbols from.")).defaultValue(ContentSource.CustomText)).build());
        this.customText = this.sgContent.add((Setting)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)new StringSetting.Builder().name("custom-text")).description("Text to write across pages. Use \\n for line breaks and {page} for page number.")).defaultValue("Signed by Tim \u2014 Page {page}\n========================\n")).visible(() -> this.contentSource.get() == ContentSource.CustomText)).build());
        this.repeatCustomText = this.sgContent.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("repeat-to-fill-pages")).description("Repeats the custom text across all selected max pages.")).defaultValue(true)).visible(() -> this.contentSource.get() == ContentSource.CustomText)).build());
        this.symbolPreset = this.sgContent.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("symbol-preset")).description("High-density symbol palette to fill pages with.")).defaultValue(SymbolPreset.DenseUnicode)).visible(() -> this.contentSource.get() == ContentSource.SymbolFlood)).build());
        this.customSymbols = this.sgContent.add((Setting)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)new StringSetting.Builder().name("extra-symbols")).description("Optional additional symbols mixed into the Symbol Flood generator.")).defaultValue("")).visible(() -> this.contentSource.get() == ContentSource.SymbolFlood)).build());
        this.fileName = this.sgContent.add((Setting)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)((StringSetting.Builder)new StringSetting.Builder().name("file-name")).description("Name of the UTF-8 .txt file inside config/meteor-client (e.g. manuscript.txt).")).defaultValue("manuscript.txt")).visible(() -> this.contentSource.get() == ContentSource.ExternalFile)).build());
        this.colorMode = this.sgStyle.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("color-mode")).description("How color codes are applied to the book text.")).defaultValue(ColorMode.None)).build());
        this.customColor = this.sgStyle.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("custom-color")).description("Color applied when Color Mode is set to CustomSingle.")).defaultValue(BookColor.DarkPurple)).visible(() -> this.colorMode.get() == ColorMode.CustomSingle)).build());
        this.textScale = this.sgStyle.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("text-scale")).description("Adjusts visual glyph width and weight to simulate text size inside book pages.")).defaultValue(TextScale.Normal)).build());
        this.boldText = this.sgStyle.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("bold")).description("Applies bold formatting (\u00a7l) to text.")).defaultValue(false)).build());
        this.italicText = this.sgStyle.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("italic")).description("Applies italic formatting (\u00a7o) to text.")).defaultValue(false)).build());
        this.obfuscatedText = this.sgStyle.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("obfuscated-matrix")).description("Applies scrambling matrix effect (\u00a7k) to text.")).defaultValue(false)).build());
        this.hasFilledCurrentScreen = false;
    }

    public void onActivate() {
        Screen screen;
        this.hasFilledCurrentScreen = false;
        if (((Boolean)this.autoTriggerOnOpen.get()).booleanValue() && (screen = this.mc.currentScreen) instanceof BookEditScreen) {
            BookEditScreen bookScreen = (BookEditScreen)screen;
            this.executeBookFill(bookScreen);
            this.hasFilledCurrentScreen = true;
        }
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (this.mc.player == null || this.mc.world == null) {
            return;
        }
        if (ManuscriptScreenCompat.isBookWorkflowScreen(this.mc.currentScreen)) {
            Screen screen = this.mc.currentScreen;
            if (screen instanceof BookEditScreen) {
                BookEditScreen bookScreen = (BookEditScreen)screen;
                if (((Boolean)this.autoTriggerOnOpen.get()).booleanValue() && !this.hasFilledCurrentScreen) {
                    this.executeBookFill(bookScreen);
                    this.hasFilledCurrentScreen = true;
                }
            }
        } else {
            this.hasFilledCurrentScreen = false;
        }
    }

    public WWidget getWidget(GuiTheme theme) {
        WHorizontalList list = theme.horizontalList();
        WButton fillNow = (WButton)list.add((WWidget)theme.button("Fill Held Book Now")).expandX().widget();
        fillNow.action = () -> {
            if (this.mc.player == null) {
                return;
            }
            Screen patt0$temp = this.mc.currentScreen;
            if (patt0$temp instanceof BookEditScreen) {
                BookEditScreen bookScreen = (BookEditScreen)patt0$temp;
                this.executeBookFill(bookScreen);
            } else {
                this.sendPacketDirectlyForHeldBook();
            }
        };
        return list;
    }

    public void executeBookFill(BookEditScreen screen) {
        if (this.mc.player == null || this.mc.getNetworkHandler() == null) {
            return;
        }
        int slot = this.getWritableBookSlot();
        if (slot == -1) {
            ChatUtils.warning((String)"You must be holding a Book and Quill.", (Object[])new Object[0]);
            return;
        }
        List<String> generatedPages = this.generatePages();
        if (generatedPages.isEmpty()) {
            ChatUtils.warning((String)"Manuscript generated 0 pages.", (Object[])new Object[0]);
            return;
        }
        Hand hand = slot == 40 ? Hand.OFF_HAND : Hand.MAIN_HAND;
        ManuscriptScreenCompat.update(screen, generatedPages, (Boolean)this.stopAtTitleScreen.get(), (String)this.defaultTitlePrep.get(), hand);
        this.mc.getNetworkHandler().sendPacket((Packet)new BookUpdateC2SPacket(slot, generatedPages, Optional.empty()));
        if (((Boolean)this.stopAtTitleScreen.get()).booleanValue()) {
            ChatUtils.info((String)"Manuscript filled %d/%d pages and opened the title screen.", (Object[])new Object[]{generatedPages.size(), ((MaxPages)((Object)this.maxPages.get())).getCount()});
        } else {
            ChatUtils.info((String)"Manuscript filled %d/%d pages (unsigned).", (Object[])new Object[]{generatedPages.size(), ((MaxPages)((Object)this.maxPages.get())).getCount()});
        }
    }

    private void sendPacketDirectlyForHeldBook() {
        if (this.mc.player == null || this.mc.getNetworkHandler() == null) {
            return;
        }
        int slot = this.getWritableBookSlot();
        if (slot == -1) {
            ChatUtils.warning((String)"Hold a Book and Quill in your main hand or offhand first.", (Object[])new Object[0]);
            return;
        }
        List<String> generatedPages = this.generatePages();
        if (generatedPages.isEmpty()) {
            ChatUtils.warning((String)"Manuscript generated 0 pages; no book update was sent.", (Object[])new Object[0]);
            return;
        }
        this.mc.getNetworkHandler().sendPacket((Packet)new BookUpdateC2SPacket(slot, generatedPages, Optional.empty()));
        ChatUtils.info((String)"Manuscript sent %d pages to held book (unsigned).", (Object[])new Object[]{generatedPages.size()});
    }

    private int getWritableBookSlot() {
        ItemStack mainHand = this.mc.player.getMainHandStack();
        if (mainHand.isOf(Items.WRITABLE_BOOK)) {
            return MinecraftCompat.selectedSlot(this.mc.player.getInventory());
        }
        ItemStack offHand = this.mc.player.getOffHandStack();
        if (offHand.isOf(Items.WRITABLE_BOOK)) {
            return 40;
        }
        return -1;
    }

    private List<String> generatePages() {
        int targetPages = ((MaxPages)((Object)this.maxPages.get())).getCount();
        int maxChars = (Integer)this.charsPerPage.get();
        ArrayList<String> pages = new ArrayList<String>(targetPages);
        switch (((ContentSource)((Object)this.contentSource.get())).ordinal()) {
            case 1: {
                Object palette = ((SymbolPreset)((Object)this.symbolPreset.get())).getChars() + (String)this.customSymbols.get();
                if (((String)palette).isEmpty()) {
                    palette = SymbolPreset.DenseUnicode.getChars();
                }
                for (int p = 1; p <= targetPages; ++p) {
                    StringBuilder rawPage = new StringBuilder(maxChars);
                    for (int i = 0; i < maxChars; ++i) {
                        if (i > 0 && i % 19 == 0) {
                            rawPage.append('\n');
                            continue;
                        }
                        char c = ((String)palette).charAt(ThreadLocalRandom.current().nextInt(((String)palette).length()));
                        rawPage.append(c);
                    }
                    pages.add(this.applyScaleAndStyling(rawPage.toString(), p, maxChars));
                }
                break;
            }
            case 2: {
                String bannerTemplate = "\u2554\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2557\n\u2551   TIM  ADDON    \u2551\n\u2551   MANUSCRIPT    \u2551\n\u2551    PAGE #{page}     \u2551\n\u255a\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u255d\n\u2580\u2584\u2580\u2584\u2580\u2584\u2580\u2584\u2580\u2584\u2580\u2584\u2580\u2584\u2580\u2584\u2580\u2584\u2580\n\u2593\u2592\u2591 TRAIL  HUNTER \u2591\u2592\u2593\n\u2584\u2580\u2584\u2580\u2584\u2580\u2584\u2580\u2584\u2580\u2584\u2580\u2584\u2580\u2584\u2580\u2584\u2580\u2584";
                for (int p = 1; p <= targetPages; ++p) {
                    String raw = bannerTemplate.replace("{page}", String.valueOf(p));
                    pages.add(this.applyScaleAndStyling(raw, p, maxChars));
                }
                break;
            }
            case 3: {
                String fullContent = this.loadExternalFile();
                pages.addAll(this.splitStreamIntoPages(fullContent, targetPages, maxChars));
                break;
            }
            case 0: {
                String base = ((String)this.customText.get()).replace("\\n", "\n");
                if (((Boolean)this.repeatCustomText.get()).booleanValue()) {
                    for (int p = 1; p <= targetPages; ++p) {
                        String pageText = base.replace("{page}", String.valueOf(p));
                        pages.add(this.applyScaleAndStyling(pageText, p, maxChars));
                    }
                    break;
                }
                pages.addAll(this.splitStreamIntoPages(base, targetPages, maxChars));
            }
        }
        return pages;
    }

    private List<String> splitStreamIntoPages(String rawStream, int targetPages, int maxChars) {
        ArrayList<String> result = new ArrayList<String>();
        if (rawStream == null || rawStream.isEmpty()) {
            return result;
        }
        int index = 0;
        for (int pageNum = 1; index < rawStream.length() && pageNum <= targetPages; ++pageNum) {
            int lastNewline;
            int lastSpace;
            int breakPoint;
            int end = Math.min(index + maxChars, rawStream.length());
            String chunk = rawStream.substring(index, end).replace("{page}", String.valueOf(pageNum));
            String formatted = this.applyScaleAndStyling(chunk, pageNum, Integer.MAX_VALUE);
            while (formatted.length() > maxChars && end > index + 1) {
                int overflow = formatted.length() - maxChars;
                end = Math.max(index + 1, end - overflow);
                chunk = rawStream.substring(index, end).replace("{page}", String.valueOf(pageNum));
                formatted = this.applyScaleAndStyling(chunk, pageNum, Integer.MAX_VALUE);
            }
            if (end < rawStream.length() && (breakPoint = Math.max(lastSpace = rawStream.lastIndexOf(32, end - 1), lastNewline = rawStream.lastIndexOf(10, end - 1))) > index + (end - index) * 2 / 3) {
                end = breakPoint + 1;
                chunk = rawStream.substring(index, end).replace("{page}", String.valueOf(pageNum));
            }
            result.add(this.applyScaleAndStyling(chunk, pageNum, maxChars));
            index = end;
        }
        return result;
    }

    private String applyScaleAndStyling(String input, int pageNumber, int maxChars) {
        String scaled = this.transformScale(input, (TextScale)((Object)this.textScale.get()));
        StringBuilder styled = new StringBuilder();
        String styleCodes = this.getFormattingSuffix();
        ColorMode mode = (ColorMode)((Object)this.colorMode.get());
        if (mode == ColorMode.None) {
            if (!styleCodes.isEmpty()) {
                styled.append(styleCodes);
            }
            styled.append(scaled);
        } else if (mode == ColorMode.CustomSingle) {
            styled.append('\u00a7').append(((BookColor)((Object)this.customColor.get())).getCode()).append(styleCodes).append(scaled);
        } else if (mode == ColorMode.RandomPerPage) {
            styled.append('\u00a7').append(this.randomColorCode()).append(styleCodes).append(scaled);
        } else if (mode == ColorMode.RandomPerLine) {
            String[] lines = scaled.split("\n", -1);
            for (int i = 0; i < lines.length; ++i) {
                if (i > 0) {
                    styled.append('\n');
                }
                styled.append('\u00a7').append(this.randomColorCode()).append(styleCodes).append(lines[i]);
            }
        } else if (mode == ColorMode.RandomPerCharacter) {
            for (int i = 0; i < scaled.length(); ++i) {
                char c = scaled.charAt(i);
                if (c == '\n' || c == ' ') {
                    styled.append(c);
                    continue;
                }
                styled.append('\u00a7').append(this.randomColorCode()).append(styleCodes).append(c);
            }
        }
        String finalStr = styled.toString();
        if (finalStr.length() > maxChars && (Character.isHighSurrogate((finalStr = finalStr.substring(0, maxChars)).charAt(finalStr.length() - 1)) || finalStr.endsWith("\u00a7"))) {
            finalStr = finalStr.substring(0, finalStr.length() - 1);
        }
        return finalStr;
    }

    private String getFormattingSuffix() {
        StringBuilder sb = new StringBuilder();
        if (this.textScale.get() == TextScale.LargeBold || ((Boolean)this.boldText.get()).booleanValue()) {
            sb.append("\u00a7l");
        }
        if (((Boolean)this.italicText.get()).booleanValue()) {
            sb.append("\u00a7o");
        }
        if (((Boolean)this.obfuscatedText.get()).booleanValue()) {
            sb.append("\u00a7k");
        }
        return sb.toString();
    }

    private char randomColorCode() {
        BookColor[] values = BookColor.values();
        return values[ThreadLocalRandom.current().nextInt(values.length)].getCode();
    }

    private String transformScale(String text, TextScale scale) {
        if (scale == TextScale.Normal) {
            return text;
        }
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); ++i) {
            char c = text.charAt(i);
            if (scale == TextScale.WideFullwidth) {
                if (c >= '!' && c <= '~') {
                    out.append((char)(c - 33 + 65281));
                    continue;
                }
                if (c == ' ') {
                    out.append('\u3000');
                    continue;
                }
                out.append(c);
                continue;
            }
            if (scale == TextScale.LargeBold) {
                String smallCaps = "\u1d00\u0299\u1d04\u1d05\u1d07\ua730\u0262\u029c\u026a\u1d0a\u1d0b\u029f\u1d0d\u0274\u1d0f\u1d18\u01eb\u0280s\u1d1b\u1d1c\u1d20\u1d21x\u028f\u1d22";
                if (c >= 'a' && c <= 'z') {
                    out.append(smallCaps.charAt(c - 97));
                    continue;
                }
                out.append(c);
                continue;
            }
            if (scale != TextScale.Compact) continue;
            if (c >= 'A' && c <= 'Z') {
                out.append(Character.toLowerCase(c));
                continue;
            }
            out.append(c);
        }
        return out.toString();
    }

    private String loadExternalFile() {
        Path name;
        Path directory = FabricLoader.getInstance().getConfigDir().resolve("meteor-client").normalize();
        try {
            name = Path.of((String)this.fileName.get(), new String[0]);
        }
        catch (InvalidPathException e) {
            ChatUtils.warning((String)"Invalid Manuscript file name.", (Object[])new Object[0]);
            return "";
        }
        if (name.isAbsolute() || name.getRoot() != null || name.getNameCount() != 1 || name.toString().isBlank() || name.toString().equals(".") || name.toString().equals("..")) {
            ChatUtils.warning((String)"Manuscript file name must be a file inside config/meteor-client.", (Object[])new Object[0]);
            return "";
        }
        Path file = directory.resolve(name).normalize();
        if (!file.startsWith(directory)) {
            ChatUtils.warning((String)"Manuscript file must be inside config/meteor-client.", (Object[])new Object[0]);
            return "";
        }
        if (!Files.isRegularFile(file, new LinkOption[0])) {
            ChatUtils.warning((String)("Manuscript file not found: " + String.valueOf(file)), (Object[])new Object[0]);
            return "";
        }
        try {
            Path realDirectory = directory.toRealPath(new LinkOption[0]);
            Path realFile = file.toRealPath(new LinkOption[0]);
            if (!realFile.startsWith(realDirectory)) {
                ChatUtils.warning((String)"Manuscript file must resolve inside config/meteor-client.", (Object[])new Object[0]);
                return "";
            }
            return Files.readString(realFile, StandardCharsets.UTF_8);
        }
        catch (IOException e) {
            ChatUtils.error((String)"Failed to read manuscript file %s: %s", (Object[])new Object[]{file, e.getMessage()});
            return "";
        }
    }

    public static enum MaxPages {
        Pages_1(1),
        Pages_5(5),
        Pages_10(10),
        Pages_25(25),
        Pages_50(50),
        Pages_75(75),
        Pages_100(100);

        private final int count;

        private MaxPages(int count) {
            this.count = count;
        }

        public int getCount() {
            return this.count;
        }

        public String toString() {
            return this.count + (this.count == 1 ? " Page" : " Pages");
        }
    }

    public static enum ContentSource {
        CustomText,
        SymbolFlood,
        AsciiBanner,
        ExternalFile;

    }

    public static enum SymbolPreset {
        DenseUnicode("\u2588\u2593\u2592\u2591\u2580\u2584\u258c\u2590\u25a0\u25a1\u25b2\u25bc\u25c6\u25c7\u25cf\u25cb\u2605\u2606"),
        CjkHeavy("\u9f8d\u9cf3\u9b51\u9b45\u9b4d\u9b4e\u9b31\u7228\u7675\u9a6b\u9ea4\u9f97\u9f96Bi"),
        RunicGlyphs("\u16a0\u16a2\u16a6\u16a8\u16b1\u16b2\u16b7\u16b9\u16ba\u16be\u16c1\u16c3\u16c7\u16c8\u16c9\u16ca\u16cf\u16d2\u16d6\u16d7\u16da\u16dc\u16de\u16df"),
        MathAndBox("\u256c\u256b\u256a\u2569\u2568\u2567\u2566\u2565\u2564\u2563\u2562\u2561\u2560\u255f\u255e\u255d\u255c\u255b\u255a\u2559\u2558\u2557\u2556\u2555\u2554\u2553\u2552"),
        GlitchMatrix("\u0e3f\u20aa\u20ab\u20ac\u20ad\u20ae\u20af\u20b0\u20b1\u20b2\u20b3\u20b4\u20b5\u20b6\u20b7\u20b8\u20b9\u20ba\u20bb\u20bc\u20bd\u20be\u20bf");

        private final String chars;

        private SymbolPreset(String chars) {
            this.chars = chars;
        }

        public String getChars() {
            return this.chars;
        }
    }

    public static enum ColorMode {
        None,
        CustomSingle,
        RandomPerPage,
        RandomPerLine,
        RandomPerCharacter;

    }

    public static enum BookColor {
        Black('0'),
        DarkBlue('1'),
        DarkGreen('2'),
        DarkAqua('3'),
        DarkRed('4'),
        DarkPurple('5'),
        Gold('6'),
        Gray('7'),
        DarkGray('8'),
        Blue('9'),
        Green('a'),
        Aqua('b'),
        Red('c'),
        LightPurple('d'),
        Yellow('e'),
        White('f');

        private final char code;

        private BookColor(char code) {
            this.code = code;
        }

        public char getCode() {
            return this.code;
        }
    }

    public static enum TextScale {
        Compact,
        Normal,
        LargeBold,
        WideFullwidth;

    }
}

