package com.griefkit.hud;

import com.mojang.authlib.GameProfile;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.config.Config;
import meteordevelopment.meteorclient.systems.friends.Friends;
import meteordevelopment.meteorclient.systems.hud.HudElement;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.hud.HudGroup;
import meteordevelopment.meteorclient.systems.hud.HudRenderer;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import net.minecraft.world.GameMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Always-visible player list inspired by Meteor's BetterTab module and the
 * standalone Better Tab mod. Mirrors the useful BetterTab options (columns,
 * scale, self/friend highlighting, gamemode, latency and colors) and adds a
 * friends-only filter.
 */
public class BetterTabHud extends HudElement {
    public static final HudGroup GROUP = new HudGroup("RARA HUD");
    public static final HudElementInfo<BetterTabHud> INFO = new HudElementInfo<>(
        GROUP,
        "better-tab",
        "Always-visible BetterTab-style player list with friends-only filtering, ping and colors.",
        BetterTabHud::new
    );

    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgColors = settings.createGroup("Colors");
    private final SettingGroup sgPing = settings.createGroup("Ping");

    // General (mirrors Meteor BetterTab + standalone Better Tab)
    private final Setting<Integer> tablistSize = sgGeneral.add(new IntSetting.Builder()
        .name("tablist-size")
        .description("How many players in total to display.")
        .defaultValue(100)
        .min(1)
        .sliderRange(1, 1000)
        .build()
    );

    private final Setting<Integer> columnHeight = sgGeneral.add(new IntSetting.Builder()
        .name("column-height")
        .description("How many players to display in each column.")
        .defaultValue(20)
        .min(1)
        .sliderRange(1, 1000)
        .build()
    );

    private final Setting<Double> scale = sgGeneral.add(new DoubleSetting.Builder()
        .name("scale")
        .description("Overall scale of the player list.")
        .defaultValue(1.0)
        .min(0.5)
        .max(3.0)
        .sliderRange(0.5, 2.0)
        .decimalPlaces(2)
        .build()
    );

    private final Setting<Boolean> highlightSelf = sgGeneral.add(new BoolSetting.Builder()
        .name("highlight-self")
        .description("Highlight yourself in the player list.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> highlightFriends = sgGeneral.add(new BoolSetting.Builder()
        .name("highlight-friends")
        .description("Highlight friends in the player list using Meteor's friend color.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> friendsOnly = sgGeneral.add(new BoolSetting.Builder()
        .name("friends-only")
        .description("Only show players that are listed in Meteor's Friends.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> accurateLatency = sgGeneral.add(new BoolSetting.Builder()
        .name("accurate-latency")
        .description("Show latency as a number in the player list. When off, draws ping bars instead.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> showPing = sgGeneral.add(new BoolSetting.Builder()
        .name("show-ping")
        .description("Show latency in the player list.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> showGameMode = sgGeneral.add(new BoolSetting.Builder()
        .name("gamemode")
        .description("Display gamemode next to the nick.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> forceClientFirst = sgGeneral.add(new BoolSetting.Builder()
        .name("force-client-first")
        .description("Always put yourself at the top of the list.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> showTotalPlayers = sgGeneral.add(new BoolSetting.Builder()
        .name("show-total-players")
        .description("Show the total displayed player count above the columns.")
        .defaultValue(false)
        .build()
    );

    private final Setting<String> totalPlayersFormat = sgGeneral.add(new StringSetting.Builder()
        .name("total-players-format")
        .description("Format for the total player count. %d is replaced by the count.")
        .defaultValue("(%d online)")
        .visible(showTotalPlayers::get)
        .build()
    );

    private final Setting<Boolean> textShadow = sgGeneral.add(new BoolSetting.Builder()
        .name("text-shadow")
        .description("Draw text with a shadow.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Double> padding = sgGeneral.add(new DoubleSetting.Builder()
        .name("padding")
        .description("Padding inside the player list box.")
        .defaultValue(4.0)
        .min(0.0)
        .max(20.0)
        .sliderRange(0.0, 12.0)
        .decimalPlaces(1)
        .build()
    );

    // Colors
    private final Setting<SettingColor> selfColor = sgColors.add(new ColorSetting.Builder()
        .name("self-color")
        .description("The color to highlight your name with.")
        .defaultValue(new SettingColor(250, 130, 30))
        .build()
    );

    private final Setting<SettingColor> backgroundColor = sgColors.add(new ColorSetting.Builder()
        .name("background-color")
        .description("Background color of the player list box.")
        .defaultValue(new SettingColor(0, 0, 0, 128))
        .build()
    );

    private final Setting<SettingColor> cellColor = sgColors.add(new ColorSetting.Builder()
        .name("cell-color")
        .description("Background color of each player cell.")
        .defaultValue(new SettingColor(255, 255, 255, 32))
        .build()
    );

    private final Setting<SettingColor> nameColor = sgColors.add(new ColorSetting.Builder()
        .name("name-color")
        .description("Default player name color.")
        .defaultValue(new SettingColor(255, 255, 255))
        .build()
    );

    private final Setting<SettingColor> spectatorColor = sgColors.add(new ColorSetting.Builder()
        .name("spectator-color")
        .description("Name color for spectators.")
        .defaultValue(new SettingColor(255, 255, 255, 144))
        .build()
    );

    // Ping
    private final Setting<String> pingFormat = sgPing.add(new StringSetting.Builder()
        .name("ping-format")
        .description("Numeric ping format. %d is replaced by the latency in ms.")
        .defaultValue("%dms")
        .visible(() -> showPing.get() && accurateLatency.get())
        .build()
    );

    private final Setting<Integer> mediumPing = sgPing.add(new IntSetting.Builder()
        .name("medium-ping")
        .description("Latency in ms at which the medium ping color starts.")
        .defaultValue(150)
        .min(0)
        .max(2000)
        .sliderRange(20, 1500)
        .build()
    );

    private final Setting<Integer> highPing = sgPing.add(new IntSetting.Builder()
        .name("high-ping")
        .description("Latency in ms at which the high ping color starts.")
        .defaultValue(300)
        .min(0)
        .max(4000)
        .sliderRange(200, 2000)
        .build()
    );

    private final Setting<SettingColor> pingColorNone = sgPing.add(new ColorSetting.Builder()
        .name("ping-color-none")
        .description("Color for unknown latency.")
        .defaultValue(new SettingColor(176, 176, 176))
        .build()
    );

    private final Setting<SettingColor> pingColorLow = sgPing.add(new ColorSetting.Builder()
        .name("ping-color-low")
        .description("Color for low latency.")
        .defaultValue(new SettingColor(126, 255, 112))
        .build()
    );

    private final Setting<SettingColor> pingColorMedium = sgPing.add(new ColorSetting.Builder()
        .name("ping-color-medium")
        .description("Color for medium latency.")
        .defaultValue(new SettingColor(255, 205, 112))
        .build()
    );

    private final Setting<SettingColor> pingColorHigh = sgPing.add(new ColorSetting.Builder()
        .name("ping-color-high")
        .description("Color for high latency.")
        .defaultValue(new SettingColor(255, 112, 112))
        .build()
    );

    public BetterTabHud() {
        super(INFO);
    }

    @Override
    public void render(HudRenderer renderer) {
        List<Row> rows = collectRows();
        if (rows.isEmpty() && isInEditor()) rows = previewRows();
        if (rows.isEmpty()) {
            setSize(0, 0);
            return;
        }

        int limit = Math.max(1, tablistSize.get());
        if (rows.size() > limit) rows = new ArrayList<>(rows.subList(0, limit));

        double s = scale.get();
        boolean shadow = textShadow.get();
        double textScale = s;
        double textH = renderer.textHeight(shadow, textScale);
        int perColumn = Math.max(1, columnHeight.get());
        int columns = (rows.size() + perColumn - 1) / perColumn;

        double pad = padding.get() * s;
        double colGap = 2.0 * s;
        double cellPadX = 4.0 * s;
        double pingGap = 4.0 * s;
        double rowH = Math.max(12.0 * s, textH + 4.0 * s);

        String[] labels = new String[rows.size()];
        double[] nameWidths = new double[rows.size()];
        double[] pingWidths = new double[rows.size()];
        double[] colWidths = new double[columns];
        int maxRows = 1;

        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            String label = stripFormatting(row.name);
            if (showGameMode.get()) label = label + " [" + gameModeTag(row.gameMode) + "]";
            labels[i] = label;
            nameWidths[i] = renderer.textWidth(label, shadow, textScale);

            double pingW = 0.0;
            if (showPing.get()) {
                pingW = accurateLatency.get()
                    ? renderer.textWidth(pingLabel(row.ping), shadow, textScale)
                    : 10.0 * s;
            }
            pingWidths[i] = pingW;

            int col = i / perColumn;
            int rowInCol = i % perColumn;
            maxRows = Math.max(maxRows, rowInCol + 1);

            double cellW = cellPadX * 2.0 + nameWidths[i] + (pingW > 0.0 ? pingGap + pingW : 0.0);
            colWidths[col] = Math.max(colWidths[col], cellW);
        }

        double columnsWidth = 0.0;
        for (double w : colWidths) columnsWidth += w;
        if (columns > 1) columnsWidth += colGap * (columns - 1);

        String header = showTotalPlayers.get() ? formatTotal(rows.size()) : null;
        double headerW = header != null ? renderer.textWidth(header, shadow, textScale) : 0.0;
        double headerH = header != null ? textH + 2.0 * s : 0.0;

        double contentW = Math.max(columnsWidth, headerW);
        double width = contentW + pad * 2.0;
        double height = pad * 2.0 + headerH + maxRows * rowH;
        setSize(width, height);

        Color bg = copy(backgroundColor.get());
        if (bg.a > 0) renderer.quad(x, y, width, height, bg);

        double cursorY = y + pad;
        if (header != null) {
            renderer.text(header, x + (width - headerW) / 2.0, cursorY, copy(nameColor.get()), shadow, textScale);
            cursorY += headerH;
        }

        double cellH = Math.max(1.0, rowH - 1.0 * s);
        double startX = x + pad + (contentW - columnsWidth) / 2.0;
        double columnX = startX;

        for (int c = 0; c < columns; c++) {
            int start = c * perColumn;
            int end = Math.min(rows.size(), start + perColumn);
            double cellY = cursorY;

            for (int i = start; i < end; i++) {
                Row row = rows.get(i);

                Color cell = copy(cellColor.get());
                if (cell.a > 0) renderer.quad(columnX, cellY, colWidths[c], cellH, cell);

                double textY = cellY + (cellH - textH) / 2.0;
                renderer.text(labels[i], columnX + cellPadX, textY, rowColor(row), shadow, textScale);

                if (showPing.get()) {
                    if (accurateLatency.get()) {
                        double pingW = pingWidths[i];
                        double pingX = columnX + colWidths[c] - cellPadX - pingW;
                        renderer.text(pingLabel(row.ping), pingX, textY, pingColor(row.ping), shadow, textScale);
                    } else {
                        double iconW = 9.4 * s;
                        double iconX = columnX + colWidths[c] - cellPadX - iconW;
                        drawPingBars(renderer, iconX, cellY + cellH / 2.0, row.ping, s);
                    }
                }

                cellY += rowH;
            }

            columnX += colWidths[c] + colGap;
        }
    }

    private List<Row> collectRows() {
        List<Row> rows = new ArrayList<>();
        if (mc.player == null || mc.getNetworkHandler() == null) return rows;

        List<PlayerListEntry> entries = new ArrayList<>(mc.getNetworkHandler().getListedPlayerListEntries());
        UUID selfId = mc.player.getUuid();

        //? if >=1.21.11 {
        entries.sort((a, b) -> compareEntries(a, b, selfId));
        //?} else {
        /*// On versions without a public list-order getter, sort by spectator
        // state and name so the list stays deterministic.
        entries.sort((a, b) -> compareEntriesFallback(a, b, selfId));
        *///?}

        for (PlayerListEntry entry : entries) {
            boolean self = profileId(entry.getProfile()).equals(selfId);
            boolean friend = Friends.get().isFriend(entry);
            if (friendsOnly.get() && !friend) continue;

            Text display = entry.getDisplayName();
            String name = display != null ? display.getString() : profileName(entry.getProfile());
            rows.add(new Row(name, entry.getLatency(), entry.getGameMode(), self, friend));
            if (rows.size() >= Math.max(1, tablistSize.get())) break;
        }

        return rows;
    }

    private int compareEntries(PlayerListEntry a, PlayerListEntry b, UUID selfId) {
        boolean aSelf = profileId(a.getProfile()).equals(selfId);
        boolean bSelf = profileId(b.getProfile()).equals(selfId);
        if (forceClientFirst.get() && aSelf != bSelf) return aSelf ? -1 : 1;

        //? if >=1.21.11 {
        int order = Integer.compare(b.getListOrder(), a.getListOrder());
        if (order != 0) return order;
        //?}
        return compareEntriesFallback(a, b, selfId);
    }

    private int compareEntriesFallback(PlayerListEntry a, PlayerListEntry b, UUID selfId) {
        boolean aSelf = profileId(a.getProfile()).equals(selfId);
        boolean bSelf = profileId(b.getProfile()).equals(selfId);
        if (forceClientFirst.get() && aSelf != bSelf) return aSelf ? -1 : 1;

        boolean aSpec = a.getGameMode() == GameMode.SPECTATOR;
        boolean bSpec = b.getGameMode() == GameMode.SPECTATOR;
        if (aSpec != bSpec) return aSpec ? 1 : -1;

        return profileName(a.getProfile()).compareToIgnoreCase(profileName(b.getProfile()));
    }

    private List<Row> previewRows() {
        List<Row> rows = new ArrayList<>();
        rows.add(new Row("Alex", 42, GameMode.SURVIVAL, true, false));
        rows.add(new Row("Friend", 128, GameMode.SURVIVAL, false, true));
        rows.add(new Row("Spectator", 320, GameMode.SPECTATOR, false, false));
        return rows;
    }

    private Color rowColor(Row row) {
        if (row.self && highlightSelf.get()) return copy(selfColor.get());
        if (row.friend && highlightFriends.get()) return copy(Config.get().friendColor.get());
        if (row.gameMode == GameMode.SPECTATOR) return copy(spectatorColor.get());
        return copy(nameColor.get());
    }

    private String pingLabel(int ping) {
        if (ping < 0) return "?";
        try {
            return String.format(Locale.ROOT, pingFormat.get(), ping);
        } catch (Exception ignored) {
            return ping + "ms";
        }
    }

    private Color pingColor(int ping) {
        if (ping < 0) return copy(pingColorNone.get());
        if (ping >= highPing.get()) return copy(pingColorHigh.get());
        if (ping >= mediumPing.get()) return copy(pingColorMedium.get());
        return copy(pingColorLow.get());
    }

    private void drawPingBars(HudRenderer renderer, double x, double centerY, int ping, double s) {
        Color color = pingColor(ping);
        double barW = 1.4 * s;
        double gap = 0.6 * s;
        for (int i = 0; i < 5; i++) {
            double h = (2.0 + i * 1.5) * s;
            renderer.quad(x + i * (barW + gap), centerY - h / 2.0, barW, h, color);
        }
    }

    private String formatTotal(int count) {
        try {
            return String.format(Locale.ROOT, totalPlayersFormat.get(), count);
        } catch (Exception ignored) {
            return "(" + count + " online)";
        }
    }

    private static String gameModeTag(GameMode mode) {
        if (mode == null) return "?";
        return switch (mode) {
            case SPECTATOR -> "Sp";
            case SURVIVAL -> "S";
            case CREATIVE -> "C";
            case ADVENTURE -> "A";
            default -> "?";
        };
    }

    private static String stripFormatting(String text) {
        if (text == null || text.indexOf('\u00a7') < 0) return text == null ? "" : text;
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\u00a7' && i + 1 < text.length()) {
                i++;
                continue;
            }
            out.append(c);
        }
        return out.toString();
    }

    private static String profileName(GameProfile profile) {
        //? if >=1.21.11 {
        return profile.name();
        //?} else {
        /*return profile.getName();
        *///?}
    }

    private static UUID profileId(GameProfile profile) {
        //? if >=1.21.11 {
        return profile.id();
        //?} else {
        /*return profile.getId();
        *///?}
    }

    private static Color copy(SettingColor color) {
        return new Color(color.r, color.g, color.b, color.a);
    }

    private record Row(String name, int ping, GameMode gameMode, boolean self, boolean friend) {
    }
}
