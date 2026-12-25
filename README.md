<p align="center">
  <img src="src/main/resources/assets/icon.png" width="140" alt="RARA Addon icon">
</p>

# RARA Addon

> **A 2b2t-focused Meteor Client addon. Ports are credited in the source and below; the rest is built for RARA's own use.**

RARA Addon is a client-side Fabric addon for [Meteor Client](https://meteorclient.com), built around highway work, regear defence, portal hunting, PvP utility, rendering and inventory logistics on 2b2t.

Created by **RARAsan1115**.

**Targets:** Minecraft **1.21.1** and **1.21.11**  
**Requires:** Java 21, Fabric Loader and a Meteor Client build for the matching Minecraft version.

> **1.21.11 only:** `shader`, `skybox`, `drone-camera`, `chunk-radar`, `portal-skip-finder`, `raidar`, `builder`, `bomber`, `dungeon-assistant`, `scaffold`, `signbook`, `loot-lens`, `portal-print-detector`, `portal-scraps`, `rare-item-highlighter`, the `loot-lens` HUD and the `Skipper` Xaero highlighter use 1.21.11-only APIs and are not included in the 1.21.1 jar. `chunk-radar` and `portal-skip-finder` also require Xaero's Minimap, Xaero's World Map and XaeroPlus.

## What it does

- Highway clogging and auto-walking, with optional Baritone support.
- Anti-regear, anti-piston and anti-mace defence.
- Piston-crystal PvP helpers and kill-message automation.
- Portal, respawn-anchor and dropped-item ESP.
- Elytra cosmetics and a cinematic drone camera.
- Sign filling with Stardust-style per-line templates.
- Inventory sorting, shulker dumping, kit restoration and Loot Lens container scanning with optional Autoopen.
- Extruded shape building, auto TNT bombing, dungeon highlighting and writable-book filling.
- A custom RARA GUI and several extra Meteor GUI themes.

## Categories and modules

Only modules registered by `GriefKit` are listed below.

### GriefKit (7 on 1.21.11, 6 on 1.21.1)

| Meteor name | Description |
|---|---|
| `Cross` | Places a 4-long stem with two perpendicular arms (6 blocks total) from your crosshair, in front of you, or behind you in elytra mode, with a live preview. |
| `ebounce-clogger` | Randomly places blocks behind you while flying, aimed at eBounce highway travel. Controls distance, width, height, placement rate and auto-replenish. |
| `gooner-wither` | Instantly air-places a wither by hotbar-swapping soul sand and skulls. Used by the highway cloggers as their wither engine, but also works standalone. |
| `highway-clogger` | Automates highway clogging with six selectable patterns, hole patching, optional Baritone auto-walk, auto-wither every N blocks, chest mining and highway rendering. |
| `lazy-clogger` | The smart highway clogger: detects ring and diamond highways, generates patterns, air-places them, walks with Baritone, turns at junctions and triggers withers. Formerly HighwayGoonerV2. |
| `Wither` | Builds a wither from your cursor or in front of you, with cursor search, elytra mode and a placement preview. |
| `bomber` **1.21.11** | Ported from Tim's Detonova: automatically air-places and lights TNT beneath you, with flight-only mode, timer/packet placement, hotbar or inventory supply sourcing and low-supply alerts. |

### RARASan1115 (12)

| Meteor name | Description |
|---|---|
| `anti-regear` | Blocks the opening direction of enemy shulkers and optionally the space above them, while ignoring your own placements. |
| `shulker-dumper` | Automatically opens nearby shulker boxes, chests, barrels or ender chests and dumps their contents, one stack at a time or all in one tick. |
| `anti-piston` | Defends against piston traps and crystal pushes with pre-blocking, placement on piston heads/bodies/redstone, crystal breaking, mining and air-place modes. |
| `anti-mace` | Detects enemies above you and places an obsidian cluster at max range to stop mace slams. |
| `rekit` | Sorts your inventory, places and dumps shulkers, and restores a named kit automatically on container open or with a hotkey. |
| `AutoEZ` | Sends configurable kill messages in public chat or as a whisper, with suffixes, small caps and on-pop messages. |
| `PistonCrystal` | Full port of LeavesHack's PushCrystal: piston-crystal aura with damage and self-damage checks, no-suicide, placement/break delays, mining, packet placement and the complete LeavesHack Rotate system (silent server rotation, snap-back, move-fix movement, interaction-item yaw/pitch rewriting). Rendering uses OpenHachimi's `PlaceEcho` style placement echoes (white line/side, dark-red blocked faces, configurable easing, fade time, box mode and timeout) triggered by piston and crystal placements. |
| `KekMine` | Grim-safe packet miner with decoy-hidden early finish, double-break parking, server-side tool settling, silent tool swap with hold ticks, auto-rebreak, durability protection, list filtering, debug trace and progress rendering. Its `silent-swap` setting is also honoured by KekNuker. Based on Musheor 1.7.3. |
| `kek-nuker` | Nukes blocks around you through KekMine, with sphere/cube shapes, Flatten/Litematica layer modes, Normal/Highway/Litematica/Baritone Selection modes, sorting, whitelist/blacklist, liquid protection, chunk-batched auto-pathfinding and a packet-rate kick guard. The `kek-mine` setting (on by default) auto-enables KekMine while KekNuker is on (and disables it again only if KekNuker turned it on), and breaking follows KekMine's `silent-swap` setting instead of forcing the tool into your hand. Based on Musheor 1.7.3. |
| `click-gui+` | Switches between the custom RARA GUI and Meteor's GUI, adds addon filtering and applies the RARA accent colour. |

### Render (14 on 1.21.11, 6 on 1.21.1)

| Meteor name | Description |
|---|---|
| `graveyard` | Highlights whitelisted dropped items and XP orbs with beams, enchanted-item colours, nearest-only mode, chat/sound alerts and an optional item-drop webhook. Two modes: `GRAVEYARD` (simple beams) and `HUNTERBUDDY` (crossed-plane core/halo beams, marker cube and 2D labels). |
| `flight-trail` | Cosmetic elytra wake with line or ribbon trails, configurable length/width/colour, speed-reactive smoke and cone/needle/teardrop wingtip flames. Reads the exact wingtip position straight from the rendered elytra model (with the same last-shape / first-person estimate fallback as HunterBuddy). Works on both supported versions. |
| `portal-tracker` | Tracks and highlights nether portals, end portals, end gateways and respawn anchors. Glow or spectral outlines, frame highlighting, box or guardian beams, dynamic colours, auto-marking and scan controls. |
| `portal-spawn-esp` | Client-side scan for where a nether portal could spawn around a target position, rendered as block ESP. |
| `MobGearESP` | Highlights mobs carrying player-like gear, with optional enchant checks, distance fading, tracers and chat feedback. |
| `HachimiEffect` | Local cosmetic death effects: firework bursts, lightning and a hive effect for other players, with independent target toggles for players (`target-players`) and mobs (`target-mobs`), optionally only for targets you damaged. |
| `shader` **1.21.11** | Outline, glow and fill ESP for entities, portals, storage blocks and spawners, each with its own colour. |
| `skybox` **1.21.11** | Animated shader skybox with Aurora, Nebula, Twilight, Storm Night, Deep Void, Black Hole, Milky Way and End Nebula styles, plus an optional End sky (default End style: End Nebula, ported from Solas Shader's End nebula and black hole). |
| `drone-camera` **1.21.11** | Cinematic third-person camera that films your flight and picks its own shots. |
| `chunk-radar` **1.21.11** | Follows the 1.12 trail from arriving chunks, fits a line through the hits, remembers trails and marks them on Xaero. Requires Xaero's Minimap, Xaero's World Map and XaeroPlus. |
| `raidar` **1.21.11** | Ported from Tim's Raidar: finds and highlights stashes with advanced block scanning, custom Y limits, beam thresholds, chest minecarts, item frames and beds, with chat/sound notifications. |
| `dungeon-assistant` **1.21.11** | Ported from Tim's Dungeon Assistant: scans dungeon chunks for spawners, chests, minecarts, misrotated deepslate and custom blocks, highlighting them with glow, spectral or pulse styles, beams and 2D/3D markers. |
| `rare-item-highlighter` **1.21.11** | Ported from JJ's Tools: highlights rare, unique and anomalous items in container slots (illegal enchantments, negative durability, petrified slabs, lag rockets, illegal tropical fish, renamed items/shulkers, written books and an NBT metadata search) with a configurable slot colour. inventory-highlight also covers the player inventory screen. |
| `loot-lens` **1.21.11** | Ported from Tim's Loot Lens: highlights containers confirmed to hold shulkers or custom items using glow, spectral or pulse boxes and guardian-style beams. The `autoopen` setting automatically opens nearby chests, trapped chests, barrels and shulker boxes in `autoopen-range` (1-10 blocks) using the shared container opener, opening each container only once and skipping ender chests. |

### Other Meteor categories

| Category | Meteor name | Description |
|---|---|---|
| World | `builder` **1.21.11** | Ported from Tim's Ringmaster: schematic pattern builder with only two shape types, **Penis** and **RARA**, plus layers, blueprint preview, rotation presets, pause-on-shift and auto-placement. Horizontal lays shapes flat on the ground; Vertical stands them upright ahead of your view (`vertical-distance`). The Penis pattern's middle shaft length is adjustable up to 5 blocks (`penis-length`). Placement uses OpenBep Printer's solver and air-place executor with `placement-mode` (Auto/AirPlace/Legit), `on-move` (Free/Pause/Sync), `range`, `rotation-hold`, `replace-cooldown` and `silent-place` (spoofed hotbar slot + silent aim, so the visible slot and camera never move). |
| World | `washere` | Sign-editor filler with per-line modes: MCID, date, custom text, file line, username, timestamp, UUID, Base64, Hex, ROT13 and more. Keeps the four-line sign layout and can hide text with padding. |
| World | `zenith-pearl` | Alerts a proxy account when health (including absorption) or carried totems drop below configurable thresholds. Two modes: Tell sends `/w <tell-user> <load-msg>`; Webhook posts the message (with an optional display name) to a Discord webhook URL. The text is configured with the `load-msg` (Load Msg) setting and supports `{hp}`, `{totems}` and `{player}` placeholders; alerts repeat every `cooldown` seconds while still below a threshold. |
| World | `art-webhook` | Reports new banner patterns and filled maps in item frames to separate Discord webhooks, each with an optional rendered PNG. Banner patterns are deduplicated by base colour and layers; maps by dimension, frame position and map ID. Scan radius goes up to 320 chunks, limited by loaded chunks. |
| World | `portal-print-detector` **1.21.11** | Ported from JJ's Tools: scans Nether chunks for the four-block footprint left behind by removed nether portals (both bare-netherrack patches in nylium and hole runs), with Strict/Normal/Loose/Custom strictness, spawn-area and highway filtering, optional XaeroPlus trail-only scanning, persistent only-ping-once history, chat alerts, sound preview and rendered boxes/tracers. |
| World | `portal-scraps` **1.21.11** | Ported from JJ's Tools: scans Nether chunks for leftover obsidian clusters (stashes, bases and old builds), filters out roads and ruined portals (crying obsidian, blackstone or loot chest), detects unlit full portal frames, re-checks finds still exist, and supports spawn/highway filters, XaeroPlus trail-only scanning, persistent only-ping-once history, chat alerts, sound preview and rendered boxes/tracers. |
| World | `portal-skip-finder` **1.21.11** | Ported from Tim's Skipper: optimized trail investigator that classifies 1.12 and 1.19+ trail eras (chunk palette, liquid-new-chunks and XaeroPlus sync) and detects re-entry-exempt portal skips in the Nether. Renders portal-skip ghost portals, guardian beams, trail boxes and lava flow markers, with proximity alerts, configurable sound, a dismiss key and temporary Xaero waypoint pings. `sync-xaeroplus` and `xaero-map-coexistence` let XaeroPlus render natively without the Skipper highlighter overpainting it. Requires Xaero's Minimap, Xaero's World Map and XaeroPlus. |
| Player | `inv-cleaner` | Ported from Musheor 1.7.3: automatically disposes of unwanted items, with a blacklist/whitelist item filter, per-item drop delay, optional empty-shulker dropping with a grace period while contents sync, hotbar ignore and rotate-drop (drops behind you while stopping AutoWalk). Includes a "Blacklist inventory" button that fills the list from your current inventory. |
| Player | `inv-manager` | Ported from Musheor 1.7.3 as `inv-manager` (originally `inventory-manager`): inventory helper manager with restock amounts for tools, food and shulkers plus container-opening/swapping/stealing delays, and the full set of inventory helpers (container open, slot finding, item moving, shulker contents checks, tool/pickaxe switching and elytra/chestplate swap). |
| Player | `spin-bot` | Ported from Yamipublic: silently spins your server-side yaw and/or pitch while your camera stays still, with OFF, STATIC, ZERO, SPIN, JITTER (and UP/DOWN) modes, `yaw-add`, `custom-pitch`, `spin-speed` and `flip-ticks`. Stops rotating while attack or use is held and snaps the server back to your real camera angles when stopped or disabled. |
| Misc | `Greeter` | Sends configurable join and leave messages, publicly or by tell, optionally only for Meteor friends. |
| Misc | `skin-flicker` | Ported from PlumbillerPublic: rapidly toggles your skin layers for a flickering skin effect, with Horizontal, Vertical, Typhoon, All Simultaneously and Random modes, one-by-one or grouped toggling, fixed always-on/always-off parts per layer, and fixed or randomized delays. Resends client options so the change shows in the tab list. |
| Misc | `whisper-logger` | Ported from PlumbillerPublic: logs received and sent whispers as Discord-styled HTML archives (one file per player) under `rara-addon/WhisperLogs`. Configurable receive/send formats with `{player}` and `{message}` placeholders and three timestamp formats. |
| Misc | `MapPlacer` | Places item frames and maps on clicked blocks, or fills nearby empty frames. |
| Misc | `signbook` **1.21.11** | Ported from Tim's Manuscript: fills writable books with custom text, symbols and styling, with file presets, title pre-fill and an optional signing screen. |
| Movement | `pig-fly` | Manages Pig/Strider dummy input and `VEHICLE_MOVE` timing for hover and climb profiles. |
| Movement | `trident` | Rocketless Riptide elytra flight, ported 1:1 from OpenBep's `TridentFly`: silent rotation, smart/elytra/aimed push steering, hover, anti-float, setback recovery, fake-water Riptide bursts and chest-swap. The 1.21.11 jar gets the full port; the 1.21.1 jar keeps the lightweight fallback. |
| Movement | `disabler` | Packet-based flight used by `MaceKill`. Drives the server-side position with its own movement packets, ignores gravity, optionally pulses against floating kicks and disables itself on setbacks. |
| Movement | `scaffold` **1.21.11** | Ported from Tim's Groundwork and replaces Meteor's built-in Scaffold: dynamically places blocks under your feet to bridge gaps, scaffold and surround, with block lists, reach/place delays, silent swap, air-place, platform building and a surround mode for yourself or nearby players. |
| Combat | `mace-kill` | Acquires the nearest target, climbs above it (through `disabler` when available), drops and attacks with the best hotbar mace. Ported from Christmas Gift's `MaceKill`. |

### SpawnerFarm (5, 1.21.11 only)

Ported from HunterBuddy 1.0.7's spawner-farm suite. Requires Baritone for the loader and Xaero's Minimap, Xaero's World Map and XaeroPlus for chunk-age checks and waypoints.

| Meteor name | Description |
|---|---|
| `spawner-farm` | Spawner-farm autopilot: finds spawner rooms and shipwrecks, qualifies a site, loads its chunks, mines in, loots chests and moves on. Settings cover detection, qualification, walking chains, flight-module hand-off, sounds, logging and rendering. |
| `spawner-farm-loader` | The AreaLoader from HunterBuddy: loads chunks toward a point, along a rectangle or by spiralling from the player. Used by `spawner-farm`, also useful with other stash finders or map-saving mods. |
| `spawner-finder` | Stash finder with privacy-focused coordinate handling: scans loaded chunks for stash signatures and reports them by chat, waypoint and HUD without leaking coordinates. |
| `spawner-farm-mine` | HunterBuddy's HMine: Grim-safe packet miner with silent/visible tool swap, double-break, auto-rebreak and durability protection. Driven by `spawner-farm` while clearing rooms and shafts. |
| `spawner-farm-eat` | HunterBuddy's AutoEatSync: eats gap apples without pausing Baritone or elytra flight, avoiding rocket windows and attack swings, except at emergency health. |

## HUD elements

| HUD name | Description |
|---|---|
| `ChunkRadar` | **1.21.11 only, requires Xaero's Minimap, Xaero's World Map and XaeroPlus.** Top-down view of the 1.12 trail the `chunk-radar` module is following. |
| `SpawnerFarm` | **1.21.11 only.** Spawner-farm tally: spawners, chests, shulkers, rooms and the automaton's current state. |
| `SpawnerRun` | **1.21.11 only.** The current farm step, in a choice of styles: scrolling console log, compact card, single line or timeline band. |
| `SpawnerFarm Coverage` | **1.21.11 only.** `spawner-farm-loader` coverage map: flown legs, the current leg and planned turns, drawn with glass panels. |
| `loot-lens` | **1.21.11 only.** Counts nearby double chests, shulker boxes and ender chests tracked by `loot-lens`, with warning/critical thresholds, inline or stacked layouts, optional item icons and independent show toggles. |
| `gif` | **RARA GIFs group.** Animated GIF HUD ported from kawaii-addon, with `size`, `width`, `height`, `speed`, `random` and `gif` settings. Choices (exactly four): `America`, `Exploit` (renamed from Map), `Phoenix` (`frat-on-top-phoenix-anarchy.gif`) and `Radar` (`radar-atc.gif`). `speed` scales playback (0.1x to 5x) and `random` loops through all four GIFs in random order, switching to a different GIF after each full loop. |
| Skipper Xaero highlighter | **1.21.11 only.** Chunk highlighter registered into Xaero's map by `portal-skip-finder` for 1.12/1.19+ trail eras, portal skips and trail lava (suppressed when XaeroPlus native rendering is in use). |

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

### Title Screen Tweaks (background)

Green splash text, rotating splash text and the 2b2t direct-connect button are always active in the background. They are no longer registered as a Meteor module, so nothing appears in the module GUI.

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

- **Baritone** — required only if you enable `auto-walk` in `highway-clogger` or `lazy-clogger`, and required by the whole `SpawnerFarm` category on 1.21.11.
- **Xaero's Minimap, Xaero's World Map and XaeroPlus** — required for `chunk-radar`, `portal-skip-finder`, the `ChunkRadar` HUD and the `SpawnerFarm` category on 1.21.11.

## Build

Java 21 is required. Use the included Gradle wrapper:

```powershell
.\gradlew.bat build
```

## Credits

This addon includes code ported from other open-source projects:

- **LeavesHack** (GPL-3.0) - `PistonCrystal` (PushCrystal) and its Rotate system: `Rotation`, move-fix/keyboard/entity movement mixins, packet swing and sequenced placement helpers.
- **OpenHachimi** - `PistonCrystal`'s `PlaceEcho`-style placement echo rendering (echo math and default colours/timings).
- **OpenBep** - `builder` (Ringmaster) placement via the Printer placement solver, context simulation, air-place executor, placement rotation bridge and silent hotbar/aim spoofing.
- **HunterBuddy 1.0.7** (GPL-3.0) — the `SpawnerFarm` category: `spawner-farm`, `spawner-farm-loader`, `spawner-finder`, `spawner-farm-mine`, `spawner-farm-eat` and the `SpawnerFarm`, `SpawnerRun` and `SpawnerFarm Coverage` HUDs.
- **Tim** — `raidar` (Raidar), `builder` (Ringmaster), `bomber` (Detonova), `dungeon-assistant`, `scaffold` (Groundwork), `signbook` (Manuscript), `loot-lens` with its HUD and Autoopen, and the Skipper port inside `portal-skip-finder` with its Xaero highlighter.
- **OpenBep's TridentFly** — the full `trident` port on 1.21.11.
- **kawaii-addon** - the animated `gif` HUD element (with added playback speed and random shuffle mode); the bundled GIFs are user-supplied animations (`America`, `exploit`, `frat-on-top-phoenix-anarchy`, `radar-atc`).
- **JJ's Tools** — `portal-print-detector` (Portal Print Detector), `portal-scraps` (Portal Scraps) and `rare-item-highlighter` (Rare Item Highlighter) with their ping/spawn-area/visited-chunk/seen-store helpers.
- **PlumbillerPublic** — `skin-flicker` (Skin Flicker) and `whisper-logger` (Whisper Logger), adapted to Meteor's settings/events and Yarn mappings.
- **Yamipublic** — `spin-bot` (SpinBot), adapted to Meteor's settings/events and the addon's silent rotation system.
- **Musheor** — `KekMine`, `kek-nuker`, `inv-cleaner` and `inv-manager` (Musheor Addon 1.7.3).
- **Christmas Gift** — `MaceKill`.

## Licence

RARA Addon is distributed under the **GNU General Public License v3.0**. See [LICENSE](LICENSE) for the full text. Because it contains GPL-3.0 code, the addon and any binaries built from it must stay GPL-3.0.