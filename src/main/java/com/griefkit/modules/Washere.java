package com.griefkit.modules;

import com.griefkit.mixin.SignEditScreenAccessor;
import meteordevelopment.meteorclient.events.game.OpenScreenEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.ProvidedStringSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HangingSignEditScreen;
import net.minecraft.client.gui.screen.ingame.SignEditScreen;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * "was here" sign filler.
 *
 * <p>The original module only supported a handful of enum modes. Stardust's
 * SignatureSign per-line template system has been folded in here while keeping
 * the module id ({@code washere}) and the four-line layout. The module still
 * writes into the open sign editor instead of sending packets, so it stays
 * dependency-free across Minecraft versions.</p>
 */
public class Washere extends Module {
    public static final String[] LINE_MODES = {
        "None", "MCID", "Date", "Custom", "Empty", "File", "Username", "Username was here",
        "Timestamp", "Stardust", "Oasis", "Base64", "Hex", "0xHex", "ROT13",
        "Player UUID", "Random UUID", "Hashed UUID"
    };

    public static final String[] TIMESTAMP_TYPES = {
        "MM/DD/YY", "MM/DD/YYYY", "DD/MM/YY", "DD/MM/YYYY",
        "YYYY/MM/DD", "YYYY/DD/MM", "Day Month Year", "Month Day Year",
        "Month Year", "Year", "Day Month", "Month Day", "Unix Epoch"
    };

    public static final String[] TIMESTAMP_DELIMITERS = {
        "/", "//", "\\", "\\\\", "|", "||", "-", "_", "~", ".", ",", "x", "•", "✨"
    };

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy/MM/dd");
    private static final DateTimeFormatter MMDDYY = DateTimeFormatter.ofPattern("MM/dd/yy");
    private static final DateTimeFormatter MMDDYYYY = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    private static final DateTimeFormatter DDMMYY = DateTimeFormatter.ofPattern("dd/MM/yy");
    private static final DateTimeFormatter DDMMYYYY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter YYYYMMDD = DateTimeFormatter.ofPattern("yyyy/MM/dd");
    private static final DateTimeFormatter YYYYDDMM = DateTimeFormatter.ofPattern("yyyy/dd/MM");
    private static final int MAX_LINE_CODEPOINTS = 384;
    private static final int AUTO_DONE_MIN_TICKS = 3;

    private final SettingGroup sgLine1 = settings.createGroup("Line 1");
    private final SettingGroup sgLine2 = settings.createGroup("Line 2");
    private final SettingGroup sgLine3 = settings.createGroup("Line 3");
    private final SettingGroup sgLine4 = settings.createGroup("Line 4");
    private final SettingGroup sgOptions = settings.createGroup("Sign Options");

    private final Setting<Boolean> shortenedMonth = sgOptions.add(new BoolSetting.Builder()
        .name("shortened-month")
        .description("Shorten the month to its abbreviation in timestamps.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> secretSigns = sgOptions.add(new BoolSetting.Builder()
        .name("secret-signs")
        .description("Pad each line with spaces so the message is hidden from normal rendering.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> bypassLengthLimits = sgOptions.add(new BoolSetting.Builder()
        .name("bypass-length-limits")
        .description("Allow more than 384 characters per sign line.")
        .defaultValue(false)
        .visible(() -> !secretSigns.get())
        .build()
    );

    private final Setting<Boolean> autoDone = sgOptions.add(new BoolSetting.Builder()
        .name("auto-done")
        .description("Automatically press Done once the generated sign text has been written and confirmed on the sign editor.")
        .defaultValue(true)
        .build()
    );

    private Screen pendingAutoDone;
    private String[] pendingAutoDoneLines;
    private int pendingAutoDoneTicks;

    private final LineSettings line1 = createLine(sgLine1, 1);
    private final LineSettings line2 = createLine(sgLine2, 2);
    private final LineSettings line3 = createLine(sgLine3, 3);
    private final LineSettings line4 = createLine(sgLine4, 4);

    private final LineSettings[] lines = {line1, line2, line3, line4};

    public Washere() {
        super(Categories.World, "washere", "Prefills configured text in the sign editor.");
    }

    private LineSettings createLine(SettingGroup group, int index) {
        Setting<String> mode = group.add(new ProvidedStringSetting.Builder()
            .name("mode")
            .description("What to put on this sign line; None preserves its current text.")
            .defaultValue("None")
            .supplier(() -> LINE_MODES)
            .build()
        );

        Setting<String> text = group.add(new StringSetting.Builder()
            .name("custom-text")
            .description("Text used by Custom, Base64, Hex, 0xHex and ROT13 modes.")
            .defaultValue("")
            .visible(() -> isTextMode(mode.get()))
            .build()
        );

        Setting<Integer> fileLine = group.add(new IntSetting.Builder()
            .name("file-line")
            .description("Which line of meteor-client/autosign.txt to use.")
            .defaultValue(index)
            .range(1, 1000)
            .sliderRange(1, 420)
            .visible(() -> mode.get().equals("File"))
            .build()
        );

        Setting<String> timestampType = group.add(new ProvidedStringSetting.Builder()
            .name("timestamp-type")
            .description("Format used when the mode is Timestamp.")
            .defaultValue("Month Day Year")
            .supplier(() -> TIMESTAMP_TYPES)
            .visible(() -> mode.get().equals("Timestamp"))
            .build()
        );

        Setting<String> timestampDelimiter = group.add(new ProvidedStringSetting.Builder()
            .name("timestamp-delimiter")
            .description("Delimiter used between numeric date parts.")
            .defaultValue("/")
            .supplier(() -> TIMESTAMP_DELIMITERS)
            .visible(() -> mode.get().equals("Timestamp") && timestampType.get().contains("/"))
            .build()
        );

        return new LineSettings(mode, text, fileLine, timestampType, timestampDelimiter);
    }

    private static boolean isTextMode(String mode) {
        return mode.equals("Custom") || mode.equals("Base64") || mode.equals("Hex")
            || mode.equals("0xHex") || mode.equals("ROT13");
    }

    @EventHandler
    private void onOpenScreen(OpenScreenEvent event) {
        if (!(event.screen instanceof SignEditScreen) && !(event.screen instanceof HangingSignEditScreen)) return;

        String[] messages = ((SignEditScreenAccessor) event.screen).griefkit$getMessages();
        if (messages == null || messages.length < 4) return;

        String username = mc.player != null ? mc.player.getName().getString() : mc.getSession().getUsername();

        String[] expected = new String[4];
        for (int i = 0; i < lines.length; i++) {
            String value = buildLine(lines[i], i, username);
            if (value != null) messages[i] = limit(secretSigns.get() ? hide(value) : value);
            expected[i] = messages[i];
        }

        if (autoDone.get()) {
            pendingAutoDone = event.screen;
            pendingAutoDoneLines = expected;
            pendingAutoDoneTicks = 0;
        }
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (pendingAutoDone == null || pendingAutoDoneLines == null) return;
        if (!autoDone.get()) {
            clearPendingAutoDone();
            return;
        }
        if (mc.currentScreen != pendingAutoDone) {
            // The sign screen was closed/replaced before we could finish it.
            clearPendingAutoDone();
            return;
        }
        if (!(mc.currentScreen instanceof SignEditScreen) && !(mc.currentScreen instanceof HangingSignEditScreen)) {
            clearPendingAutoDone();
            return;
        }

        String[] messages = ((SignEditScreenAccessor) mc.currentScreen).griefkit$getMessages();
        if (messages == null || messages.length < 4) return;

        // Give the screen a few ticks to finish opening, and make sure our lines
        // survive initialization before pressing Done.
        if (pendingAutoDoneTicks < AUTO_DONE_MIN_TICKS) {
            pendingAutoDoneTicks++;
            if (!Arrays.equals(messages, pendingAutoDoneLines)) {
                System.arraycopy(pendingAutoDoneLines, 0, messages, 0, 4);
            }
            return;
        }

        if (!Arrays.equals(messages, pendingAutoDoneLines)) {
            // The editor did not keep what we wrote (or it was reset). Write it
            // again and wait another tick instead of submitting a blank sign.
            System.arraycopy(pendingAutoDoneLines, 0, messages, 0, 4);
            return;
        }

        if (pendingAutoDone.width <= 0 || pendingAutoDone.height <= 0) return;

        // Close only after the text is confirmed present. Closing runs
        // finishEditing/removed and sends the sign content to the server.
        Screen screen = pendingAutoDone;
        clearPendingAutoDone();
        screen.close();
    }

    private void clearPendingAutoDone() {
        pendingAutoDone = null;
        pendingAutoDoneLines = null;
        pendingAutoDoneTicks = 0;
    }

    @Override
    public void onDeactivate() {
        clearPendingAutoDone();
    }

    private String buildLine(LineSettings line, int index, String username) {
        String text = line.text.get();

        return switch (line.mode.get()) {
            case "None" -> null;
            case "MCID", "Username" -> username;
            case "Date" -> LocalDate.now().format(DATE_FORMAT);
            case "Custom" -> text;
            case "Empty" -> " ";
            case "File" -> getSignTextFromFile(line.fileLine.get() - 1);
            case "Username was here" -> username + " was here";
            case "Timestamp" -> getTimestamp(line);
            case "Stardust", "Oasis" -> stardustLine(index, line.mode.get(), username);
            case "Base64" -> Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8));
            case "Hex" -> toHex(text.getBytes(StandardCharsets.UTF_8));
            case "0xHex" -> "0x" + toHex(text.getBytes(StandardCharsets.UTF_8));
            case "ROT13" -> rot13(text);
            case "Player UUID" -> uuid(true, false);
            case "Random UUID" -> uuid(false, false);
            case "Hashed UUID" -> uuid(true, true);
            default -> text;
        };
    }

    private String stardustLine(int index, String mode, String username) {
        return switch (index) {
            case 0 -> mode.equals("Stardust") ? "<✨>" : "<☯>";
            case 1 -> "<" + username + ">";
            case 2 -> System.currentTimeMillis() / 1000 + " UTC";
            default -> mode.equals("Stardust") ? "<✨>" : "<☯>";
        };
    }

    private String getTimestamp(LineSettings line) {
        LocalDate date = LocalDate.now();
        String delimiter = line.timestampDelimiter.get();

        return switch (line.timestampType.get()) {
            case "MM/DD/YY" -> date.format(MMDDYY).replace("/", delimiter);
            case "MM/DD/YYYY" -> date.format(MMDDYYYY).replace("/", delimiter);
            case "DD/MM/YY" -> date.format(DDMMYY).replace("/", delimiter);
            case "DD/MM/YYYY" -> date.format(DDMMYYYY).replace("/", delimiter);
            case "YYYY/MM/DD" -> date.format(YYYYMMDD).replace("/", delimiter);
            case "YYYY/DD/MM" -> date.format(YYYYDDMM).replace("/", delimiter);
            case "Day Month Year" -> dayOfMonthSuffix(date.getDayOfMonth()) + " " + monthName(date) + " " + date.getYear();
            case "Month Day Year" -> monthName(date) + " " + dayOfMonthSuffix(date.getDayOfMonth()) + " " + date.getYear();
            case "Month Year" -> monthName(date) + " " + date.getYear();
            case "Year" -> String.valueOf(date.getYear());
            case "Day Month" -> dayOfMonthSuffix(date.getDayOfMonth()) + " of " + monthName(date);
            case "Month Day" -> monthName(date) + " " + dayOfMonthSuffix(date.getDayOfMonth());
            default -> System.currentTimeMillis() / 1000 + " UTC";
        };
    }

    private String monthName(LocalDate date) {
        String month = date.getMonth().name();
        if (shortenedMonth.get()) return month.charAt(0) + month.substring(1, 3).toLowerCase();
        return month.charAt(0) + month.substring(1).toLowerCase();
    }

    private String dayOfMonthSuffix(int dayOfMonth) {
        String day = String.valueOf(dayOfMonth);
        if (!day.endsWith("11") && day.endsWith("1")) return day + "st";
        if (!day.endsWith("12") && day.endsWith("2")) return day + "nd";
        if (!day.endsWith("13") && day.endsWith("3")) return day + "rd";
        return day + "th";
    }

    private String uuid(boolean player, boolean hashed) {
        String id = player && mc.player != null
            ? mc.player.getUuidAsString()
            : UUID.randomUUID().toString();

        if (!hashed) return id.substring(0, Math.min(8, id.length()));

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            String hash = toHex(digest.digest(id.getBytes(StandardCharsets.UTF_8)));
            return hash.substring(0, Math.min(8, hash.length()));
        } catch (Exception ignored) {
            return id.replace("-", "").substring(0, Math.min(8, id.length()));
        }
    }

    private String getSignTextFromFile(int index) {
        Path folder = FabricLoader.getInstance().getGameDir().resolve("meteor-client");
        File file = folder.resolve("autosign.txt").toFile();

        if (file.exists()) {
            try (Stream<String> stream = Files.lines(file.toPath(), StandardCharsets.UTF_8)) {
                List<String> contents = stream.toList();
                if (contents.isEmpty()) return "File was empty";
                return index >= 0 && index < contents.size()
                    ? contents.get(index)
                    : contents.get(contents.size() - 1);
            } catch (Exception ignored) {
                return "Failed to read file";
            }
        }

        try {
            //noinspection ResultOfMethodCallIgnored
            folder.toFile().mkdirs();
            //noinspection ResultOfMethodCallIgnored
            file.createNewFile();
        } catch (Exception ignored) {
            // Fall through to the hint text.
        }

        return switch (index) {
            case 0 -> "File was empty";
            case 1 -> "Please use the";
            case 2 -> "autosign.txt";
            case 3 -> "in /meteor-client";
            default -> "File not found";
        };
    }

    private String hide(String value) {
        StringBuilder padding = new StringBuilder("              ");
        while (mc.textRenderer.getWidth(padding.toString()) <= 90) padding.append(' ');
        return padding.append(value).toString();
    }

    private String rot13(String input) {
        StringBuilder result = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c >= 'a' && c <= 'z') {
                c += 13;
                if (c > 'z') c -= 26;
            } else if (c >= 'A' && c <= 'Z') {
                c += 13;
                if (c > 'Z') c -= 26;
            }
            result.append(c);
        }
        return result.toString();
    }

    private String toHex(byte[] bytes) {
        StringBuilder builder = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) builder.append(String.format("%02x", b));
        return builder.toString();
    }

    private String limit(String value) {
        if (value == null) return "";
        if (bypassLengthLimits.get()) return value;

        return value.codePoints()
            .limit(MAX_LINE_CODEPOINTS)
            .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
            .toString();
    }

    private static final class LineSettings {
        private final Setting<String> mode;
        private final Setting<String> text;
        private final Setting<Integer> fileLine;
        private final Setting<String> timestampType;
        private final Setting<String> timestampDelimiter;

        private LineSettings(
            Setting<String> mode,
            Setting<String> text,
            Setting<Integer> fileLine,
            Setting<String> timestampType,
            Setting<String> timestampDelimiter
        ) {
            this.mode = mode;
            this.text = text;
            this.fileLine = fileLine;
            this.timestampType = timestampType;
            this.timestampDelimiter = timestampDelimiter;
        }
    }
}
