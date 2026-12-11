<p align="center">
  <img src="src/main/resources/assets/icon.png" width="140" alt="RARA Addon icon">
</p>

# RARA Addon

> **A 2b2t-focused Meteor Client addon. Ports are credited in the source and below; the rest is built for RARA's own use.**

RARA Addon is a client-side Fabric addon for [Meteor Client](https://meteorclient.com), built around highway work, regear defence, portal hunting, PvP utility, rendering and inventory logistics on 2b2t.

Created by **RARAsan1115**.

**Targets:** Minecraft **1.21.1** and **1.21.11**  
**Requires:** Java 21, Fabric Loader and a Meteor Client build for the matching Minecraft version.

> **1.21.11 only:** `shader`, `skybox`, `drone-camera` and `chunk-radar` are part of the HunterBuddy render port and are not included in the 1.21.1 jar. `chunk-radar` also requires Xaero's Minimap, Xaero's World Map and XaeroPlus.

## What it does

- Highway clogging and auto-walking, with optional Baritone support.
- Anti-regear, anti-piston and anti-mace defence.
- Piston-crystal PvP helpers and kill-message automation.
- Portal, respawn-anchor and dropped-item ESP.
- Elytra cosmetics and a cinematic drone camera.
- Sign filling with Stardust-style per-line templates.
- Inventory sorting, shulker dumping and kit restoration.
- A custom RARA GUI and several extra Meteor GUI themes.

## Categories and modules

Only modules registered by `GriefKit` are listed below.

### GriefKit (6)

| Meteor name | Description |
|---|---|
| `Cross` | Places a 4-long stem with two perpendicular arms (6 blocks total) from your crosshair, in front of you, or behind you in elytra mode, with a live preview. |
| `ebounce-clogger` | Randomly places blocks behind you while flying, aimed at eBounce highway travel. Controls distance, width, height, placement rate and auto-replenish. |
| `gooner-wither` | Instantly air-places a wither by hotbar-swapping soul sand and skulls. Used by the highway cloggers as their wither engine, but also works standalone. |
| `highway-clogger` | Automates highway clogging with six selectable patterns, hole patching, optional Baritone auto-walk, auto-wither every N blocks, chest mining and highway rendering. |
| `lazy-clogger` | The smart highway clogger: detects ring and diamond highways, generates patterns, air-places them, walks with Baritone, turns at junctions and triggers withers. Formerly HighwayGoonerV2. |
| `Wither` | Builds a wither from your cursor or in front of you, with cursor search, elytra mode and a placement preview. |

### RARASan1115 (13)

| Meteor name | Description |
|---|---|
| `anti-regear` | Blocks the opening direction of enemy shulkers and optionally the space above them, while ignoring your own placements. |
| `shulker-dumper` | Automatically opens nearby shulker boxes, chests, barrels or ender chests and dumps their contents, one stack at a time or all in one tick. |
| `anti-piston` | Defends against piston traps and crystal pushes with pre-blocking, placement on piston heads/bodies/redstone, crystal breaking, mining and air-place modes. |
| `anti-mace` | Detects enemies above you and places an obsidian cluster at max range to stop mace slams. |
| `rekit` | Sorts your inventory, places and dumps shulkers, and restores a named kit automatically on container open or with a hotkey. |
| `AutoEZ` | Sends configurable kill messages in public chat or as a whisper, with suffixes, small caps and on-pop messages. |
| `PistonCrystal` | Piston-crystal aura with damage and self-damage checks, no-suicide, placement/break delays, mining, rotation, packet placement and rendering. |
| `FakeFly` | Starts vanilla elytra flight and uses fireworks without mixins. Can pause while using items and swap rockets from the main inventory. |
| `MapPlacer` | Places item frames and maps on clicked blocks, or fills nearby empty frames. |
| `HachimiEffect` | Local cosmetic death effects: firework bursts, lightning and a hive effect for other players, optionally only for players you damaged. |
| `KekMine` | Grim-safe packet miner with silent/visible tool swap, double-break, auto-rebreak, durability protection and rendering. Based on Musheor. |
| `kek-nuker` | Nukes blocks around you through KekMine, with shapes, layer/sort modes, whitelist/blacklist, liquid protection and optional pathfinding. Based on Musheor. |
| `click-gui+` | Switches between the custom RARA GUI and Meteor's GUI, adds addon filtering and applies the RARA accent colour. |

### Render (10 on 1.21.11, 6 on 1.21.1)

| Meteor name | Description |
|---|---|
| `graveyard` | Highlights whitelisted dropped items and XP orbs with beams, enchanted-item colours, nearest-only mode, chat/sound alerts and an optional item-drop webhook. Two modes: `GRAVEYARD` (simple beams) and `HUNTERBUDDY` (crossed-plane core/halo beams, marker cube and 2D labels). |
| `flight-trail` | Cosmetic elytra wake with line or ribbon trails, configurable length/width/colour, speed-reactive smoke and cone/needle/teardrop wingtip flames. Works on both supported versions. |
| `portal-tracker` | Tracks and highlights nether portals, end portals, end gateways and respawn anchors. Glow or spectral outlines, frame highlighting, box or guardian beams, dynamic colours, auto-marking and scan controls. |
| `portal-spawn-esp` | Client-side scan for where a nether portal could spawn around a target position, rendered as block ESP. |
| `MobGearESP` | Highlights mobs carrying player-like gear, with optional enchant checks, distance fading, tracers and chat feedback. |
| `title-screen-tweaks` | Green splash text, rotating splash text and a 2b2t direct-connect button. Auto-enabled and runs in the background. |
| `shader` **1.21.11** | Outline, glow and fill ESP for entities, portals, storage blocks and spawners, each with its own colour. |
| `skybox` **1.21.11** | Animated shader skybox with Aurora, Nebula, Twilight, Storm Night, Deep Void, Black Hole and Milky Way styles, plus an optional End sky. |
| `drone-camera` **1.21.11** | Cinematic third-person camera that films your flight and picks its own shots. |
| `chunk-radar` **1.21.11** | Follows the 1.12 trail from arriving chunks, fits a line through the hits, remembers trails and marks them on Xaero. Requires Xaero's Minimap, Xaero's World Map and XaeroPlus. |

### Other Meteor categories

| Category | Meteor name | Description |
|---|---|---|
| World | `washere` | Sign-editor filler with per-line modes: MCID, date, custom text, file line, username, timestamp, UUID, Base64, Hex, ROT13 and more. Keeps the four-line sign layout and can hide text with padding. |
| World | `art-webhook` | Reports new banner patterns and filled maps in item frames to separate Discord webhooks, each with an optional rendered PNG. Banner patterns are deduplicated by base colour and layers; maps by dimension, frame position and map ID. Scan radius goes up to 320 chunks, limited by loaded chunks. |
| Misc | `Greeter` | Sends configurable join and leave messages, publicly or by tell, optionally only for Meteor friends. |
| Movement | `pig-fly` | Manages Pig/Strider dummy input and `VEHICLE_MOVE` timing for hover and climb profiles. |

## HUD elements

| HUD name | Description |
|---|---|
| `ChunkRadar` | **1.21.11 only, requires Xaero's Minimap, Xaero's World Map and XaeroPlus.** Top-down view of the 1.12 trail the `chunk-radar` module is following. |

## GUI themes and features

RARA Addon registers these Meteor GUI themes:

- `RARA GUI`
- `Dark`
- `Snowy`
- `Lambda`
- `Stardust`
- `Midnight`
- `Phosphor`
- `Monochrome`

`click-gui+` switches between `RARA GUI` and Meteor's normal GUI, applies the RARA accent colour and can filter the module screen by addon.

### Themed category icons

The `GriefKit` and `RARASan1115` categories get a random themed item icon at startup. While a modules screen is open, the icons reroll every 30 minutes. This is automatic and has no module toggle.

### Discord Rich Presence

The addon initialises Discord Rich Presence automatically. It shares the current server address and player name with Discord over local IPC.

## Dependencies

You need:

- **Minecraft 1.21.1** or **Minecraft 1.21.11**
- **Java 21**
- **Fabric Loader**
- **Meteor Client** for the matching Minecraft version

Optional:

- **Baritone** — required only if you enable `auto-walk` in `highway-clogger` or `lazy-clogger`. Without Baritone, disable auto-walk and walk manually.
- **Xaero's Minimap, Xaero's World Map and XaeroPlus** — required for `chunk-radar` and the `ChunkRadar` HUD on 1.21.11.

## Build

Java 21 is required. Use the included Gradle wrapper:

```powershell
.\gradlew.bat build