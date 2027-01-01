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

### Render (15 on 1.21.11, 7 on 1.21.1)

| Meteor name | Description |
|---|---|
| `graveyard` | Highlights whitelisted dropped items and XP orbs with beams, enchanted-item colours, nearest-only mode, chat/sound alerts and an optional item-drop webhook. Two modes: `GRAVEYARD` (simple beams) and `HUNTERBUDDY` (crossed-plane core/halo beams, marker cube and 2D labels). `enchanted-only` detects every enchanted ground item even if it is not whitelisted (normal enchantments, stored enchantments/enchanted books and glint overrides are all checked), skips plain enchantable gear, and still shows non-enchantable whitelisted items such as totems, rockets and shulker boxes. |
| `flight-trail` | Cosmetic elytra wake with line or ribbon trails, configurable length/width/colour, speed-reactive smoke and cone/needle/teardrop wingtip flames. Reads the exact wingtip position straight from the rendered elytra model (with the same last-shape / first-person estimate fallback as HunterBuddy). Works on both supported versions. |
| `jump-ripple` | Draws glowing water-like ripple rings on the ground at the takeoff point whenever you jump. Configurable colour, ring count, lifetime, start/max radius, ring width and polygon segments; waves expand and fade smoothly, with a bright core and soft outer halo. Works on both supported versions. |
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
| World | `highwayGrief` | Highway-griefing module with a `mode` switch; only the selected mode's settings are shown. `Ebounce` randomly places blocks behind you while flying, with distance, width, height, placements per move, move threshold, placement delay, chance, auto-replenish, low-inventory warning and optional Hunt addon flight-module integration. Placements are executed directly through the server-side offhand swap path (sequenced one per `place-delay`, re-checked for reach and replaceability), so any positive block count works and hotbar stacks are refilled from inventory. `highway Clogger` builds up to six enableable 5×7 wall patterns with per-pattern block types, place/pattern delays, hole patching, optional Baritone auto-walk and chat suppression, ender-chest mining, highway detection and a 3-D pattern overlay. |
| World | `Wither` | Builds a wither from your cursor or in front of you, with cursor search, elytra mode and a placement preview. |
| World | `bomber` **1.21.11** | Ported from Tim's Detonova: automatically air-places and lights TNT beneath you, with flight-only mode, timer/packet placement, hotbar or inventory supply sourcing and low-supply alerts. |
| World | `washere` | Sign-editor filler with per-line modes: MCID, date, custom text, file line, username, timestamp, UUID, Base64, Hex, ROT13 and more. Keeps the four-line sign layout and can hide text with padding. `auto-done` (on by default) waits a few ticks and re-applies the generated text if the sign editor resets it, then closes the editor only after confirming the lines are present, so the configured text is written and submitted without pressing Done. |
| World | `zenith-pearl` | Alerts a proxy account when health (including absorption) or carried totems drop below configurable thresholds. Two modes: Tell sends `/w <tell-user> <load-msg>`; Webhook posts the message (with an optional display name) to a Discord webhook URL. The text is configured with the `load-msg` (Load Msg) setting and supports `{hp}`, `{totems}` and `{player}` placeholders; alerts repeat every `cooldown` seconds while still below a threshold. |
| World | `art-webhook` | Reports new banner patterns and filled maps in item frames to separate Discord webhooks, each with an optional rendered PNG. Banner patterns are deduplicated by base colour and layers; maps by dimension, frame position and map ID. Scan radius goes up to 320 chunks, limited by loaded chunks. |
| World | `portal-print-detector` **1.21.11** | Ported from JJ's Tools: scans Nether chunks for the four-block footprint left behind by removed nether portals (both bare-netherrack patches in nylium and hole runs), with Strict/Normal/Loose/Custom strictness, spawn-area and highway filtering, optional XaeroPlus trail-only scanning, persistent only-ping-once history, chat alerts, sound preview and rendered boxes/tracers. |
| World | `portal-scraps` **1.21.11** | Ported from JJ's Tools: scans Nether chunks for leftover obsidian clusters (stashes, bases and old builds), filters out roads and ruined portals (crying obsidian, blackstone or loot chest), detects unlit full portal frames, re-checks finds still exist, and supports spawn/highway filters, XaeroPlus trail-only scanning, persistent only-ping-once history, chat alerts, sound preview and rendered boxes/tracers. |
| World | `portal-skip-finder` **1.21.11** | Ported from Tim's Skipper: optimized trail investigator that classifies 1.12 and 1.19+ trail eras (chunk palette, liquid-new-chunks and XaeroPlus sync) and detects re-entry-exempt portal skips in the Nether. Renders portal-skip ghost portals, guardian beams, trail boxes and lava flow markers, with proximity alerts, configurable sound, a dismiss key and temporary Xaero waypoint pings. `sync-xaeroplus` and `xaero-map-coexistence` let XaeroPlus render natively without the Skipper highlighter overpainting it. Requires Xaero's Minimap, Xaero's World Map and XaeroPlus. |
| Player | `KekMine` | Grim-safe packet miner with decoy-hidden early finish, double-break parking, server-side tool settling, silent tool swap with hold ticks, auto-rebreak, durability protection, list filtering, debug trace and progress rendering. Its `silent-swap` setting is also honoured by KekNuker. Based on Musheor 1.7.3. |
| Player | `MendingElytra` | Multi-elytra Mending rotation, inspired by OpenBep's `ElytraSwap` (which swaps away from an elytra when its durability gets low). When the worn elytra is fully repaired (new), swaps in the most damaged elytra from the hotbar or main inventory, even if it is missing only 1 durability (`min-damage`, default `1`), so Mending repairs that one next. The swap is a single-tick vanilla inventory click sequence, keeps the repaired elytra in the damaged one's slot, and can pause in containers or while gliding, with a cooldown and chat notification. |
| Player | `kek-nuker` | Nukes blocks around you through KekMine, with sphere/cube shapes, Flatten/Litematica layer modes, Normal/Highway/Litematica/Baritone Selection modes, sorting, whitelist/blacklist, liquid protection, chunk-batched auto-pathfinding and a packet-rate kick guard. The `kek-mine` setting (on by default) auto-enables KekMine while KekNuker is on (and disables it again only if KekNuker turned it on), and breaking follows KekMine's `silent-swap` setting instead of forcing the tool into your hand. Litematica mode reads active placements from Litematica/malilib via reflection (supports Litematica 0.26+ and older package layouts, no hard dependency). Based on Musheor 1.7.3. |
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
| Combat | `anti-regear` | Blocks the opening direction of enemy shulkers and optionally the space above them, while ignoring your own placements. |
| Combat | `shulker-dumper` | Automatically opens nearby shulker boxes, chests, barrels or ender chests and dumps their contents, one stack at a time or all in one tick. |
| Combat | `anti-piston` | Defends against piston traps and crystal pushes with pre-blocking, placement on piston heads/bodies/redstone, crystal breaking, mining and air-place modes. |
| Combat | `anti-mace` | Detects enemies above you and places an obsidian cluster at max range to stop mace slams. |
| Combat | `rekit` | Sorts your inventory, places and dumps shulkers, and restores a named kit automatically on container open or with a hotkey. |
| Combat | `AutoEZ` | Sends configurable kill messages in public chat or as a whisper, with suffixes, small caps and on-pop messages. |
| Combat | `PistonCrystal` | Full port of LeavesHack's PushCrystal: piston-crystal aura with damage and self-damage checks, no-suicide, placement/break delays, mining, packet placement and the complete LeavesHack Rotate system (silent server rotation, snap-back, move-fix movement, interaction-item yaw/pitch rewriting). Rendering uses OpenHachimi's `PlaceEcho` style placement echoes (white line/side, dark-red blocked faces, configurable easing, fade time, box mode and timeout) triggered by piston and crystal placements. |
| Combat | `mace-kill` | Acquires the nearest target, climbs above it (through `disabler` when available), drops and attacks with the best hotbar mace. Ported from Christmas Gift's `MaceKill`. |

### SpawnerFarm (14, 1.21.11 only)

Ported from HunterBuddy 1.0.7: the spawner-farm autopilot plus the full set of modules it depends on, all grouped in the single `SpawnerFarm` category. Every module keeps a `-RARA` suffix so it never collides with HunterBuddy or Meteor names. Requires Baritone for the loader and Xaero's Minimap, Xaero's World Map and XaeroPlus for chunk-age checks and waypoints.

| Meteor name | Description |
|---|---|
| `SpawnerDetector-RARA` | HunterBuddy's SpawnerDetector (autopilot): finds classic monster room dungeons and shipwrecks, qualifies a site, loads its chunks, mines in, loots chests and moves on. Settings cover detection, qualification, walking chains, flight-module hand-off, sounds, logging and rendering. |
| `arealoader-RARA` | The AreaLoader from HunterBuddy: loads chunks toward a point, along a rectangle or by spiralling from the player. Useful with stash finders or map-saving mods. |
| `h-mine-RARA` | HunterBuddy's HMine: Grim-safe packet miner with silent/visible tool swap, double-break, auto-rebreak and durability protection. |
| `auto-eat-sync-RARA` | HunterBuddy's AutoEatSync: eats gap apples without pausing Baritone or the fly, dodging AutoFlyingRegear, rocket windows and KillAuraPlus swings, except at emergency health, where it eats first and Baritone waits. |
| `kill-aura-plus-RARA` | HunterBuddy's KillAuraPlus: attacks what you choose, with the weapon that hurts it most, on the beat that does full damage. |
| `AutoFlyingRegear-RARA` | Automatically creates a platform and restocks rockets/elytras from the ender chest while flying. |
| `ElytraRecast-RARA` | Flight recovery fallback that monitors and recovers when you stop flying or drop too low. |
| `elytra-keeper-RARA` | Keeps a working elytra on: swaps in a fresh one when it wears out, puts one on a bare chest, and can wear a chestplate while you are hit or on demand. |
| `grim-scaffold-RARA` | Places predicted blocks directly under your feet in air, or clicks visible support faces. |
| `hotbar-refill-RARA` | Tops up hotbar stacks from your inventory before they run out (also answers to `replenish`). |
| `Pitch40-RARA` | Utility for Pitch40 elytra flying. Syncs bounds with Meteor's ElytraFly and auto-enables on reconnect. |
| `pitch40-classic-RARA` | Standalone +40/-40 oscillation elytra flight (does not use Meteor's ElytraFly), with HunterBuddy's Pitch40Util firework logic. |
| `RocketFly-RARA` | Maintains a level Y-flight with fireworks and smooth pitch control. |
| `waypoint-follower-RARA` | Advanced waypoint-following system with multi-dimensional flight support. |

## HUD elements

| HUD name | Description |
|---|---|
| `ChunkRadar` | **1.21.11 only, requires Xaero's Minimap, Xaero's World Map and XaeroPlus.** Top-down view of the 1.12 trail the `chunk-radar` module is following. |
| `SpawnerFarm` | **1.21.11 only.** Spawner-farm tally: spawners, chests, shulkers, rooms and the automaton's current state. |
| `SpawnerRun` | **1.21.11 only.** The current farm step, in a choice of styles: scrolling console log, compact card, single line or timeline band. |
| `SpawnerFarm Coverage` | **1.21.11 only.** `arealoader-RARA` coverage map: flown legs, the current leg and planned turns, drawn with glass panels. |
| `loot-lens` | **1.21.11 only.** Counts nearby double chests, shulker boxes and ender chests tracked by `loot-lens`, with warning/critical thresholds, inline or stacked layouts, optional item icons and independent show toggles. |
| `gif` | **RARA GIFs group.** Animated GIF HUD ported from kawaii-addon, with `size`, `width`, `height`, `speed`, `random` and `gif` settings. Choices (exactly four): `America`, `Exploit` (renamed from Map), `Phoenix` (`frat-on-top-phoenix-anarchy.gif`) and `Radar` (`radar-atc.gif`). `speed` scales playback (0.1x to 5x) and `random` loops through all four GIFs in random order, switching to a different GIF after each full loop. Each HUD element registers its own texture id (and reloads safely if a texture is externally closed), so multiple GIF elements can run at any size, including the same GIF twice, without crashing. |
| `better-tab` | **RARA HUD group.** Always-visible BetterTab-style player list for both supported versions. Mirrors Meteor's BetterTab options (`tablist-size`, `column-height`, `highlight-self`, `self-color`, `highlight-friends` using Meteor's friend color, `accurate-latency`, `gamemode`) and adds `scale`, `friends-only` filtering, numeric ping (`ping-format`, `medium-ping`, `high-ping`, low/medium/high/unknown colors) or ping bars, `force-client-first`, `show-total-players` with `total-players-format`, background/cell/name/spectator colors, `text-shadow` and `padding`. A demo preview is shown in the HUD editor when not connected. |
| `Speed-bps` (`speed-bps`) | **RARA HUD group.** Shows horizontal movement speed in blocks per second, for example `12.0b/s`, sampled from position changes each tick with smoothing and teleport rejection. Settings: `decimals` (0-2) and text `color`/`shadow`; previews `12.0b/s` in the HUD editor when not connected. |
| `potion-bars` | **RARA HUD group.** Active potion effects rendered as rounded duration pills with a filled bar, darker remainder and centered duration text in seconds (for example `14.7`, `duration-decimals` 0-3). `blacklist-effects` hides listed effects from the HUD (accepts plain IDs such as `speed` or namespaced IDs such as `minecraft:speed`). Effect name and amplifier can be shown above or to the left. Includes `bar-width`, `bar-height`, `spacing`, `scale`, `padding`, optional background, `show-ambient`, `show-infinite` with `infinite-text`, `sort` (duration/name/amplifier), opacity and remainder darkness. Color modes: `EFFECT` (vivid per-effect palette with Strength yellow, Turtle Master/Resistance blue and over 30 other effects), `VANILLA` (potion color) or `CUSTOM`; name and duration colors and text scale/shadow are configurable. A demo preview is shown in the HUD editor when no effects are active. |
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

Meteor's standard modules screen is used for every theme. The RARA custom module screen only opens while the `RARA GUI` theme is selected, so the addon no longer hijacks the normal Meteor GUI.

The opt-in RARA module screen is styled after OpenHachimi's ClickGUI: a dark three-stop gradient backdrop, floating category panels (RARA's own categories first) with gradient header bars, animated pastel-gradient rows for enabled modules, sliding hover highlights, a search box, module description tooltips and an addon filter chip. Drag a category header to move its panel, click or right-click a header to collapse/expand it, left-click a module to toggle it, right-click a module to open its Meteor settings screen, scroll to pan the canvas, press `/` to search and **Shift+F1** to reset the panel layout. The portrait/narrow layouts automatically switch between one and four columns.

### Title Screen Tweaks (background)

Green splash text, rotating splash text and the 2b2t direct-connect button are always active in the background. They are no longer registered as a Meteor module, so nothing appears in the module GUI.

### Themed category icons

The `SpawnerFarm` category (1.21.11 only) gets a random themed item icon at startup. While a modules screen is open, the icon rerolls every 30 minutes. This is automatic and has no module toggle.

### Discord Rich Presence

The addon initialises Discord Rich Presence automatically. It shares the current server address and player name with Discord over local IPC.

## Dependencies

You need:

- **Minecraft 1.21.1** or **Minecraft 1.21.11**
- **Java 21**
- **Fabric Loader**
- **Meteor Client** for the matching Minecraft version

Optional:

- **Baritone** — required only if you enable `auto-walk` in `highwayGrief` (`highway Clogger` mode), and required by the whole `SpawnerFarm` category on 1.21.11.
- **Xaero's Minimap, Xaero's World Map and XaeroPlus** — required for `chunk-radar`, `portal-skip-finder`, the `ChunkRadar` HUD and the `SpawnerFarm` category on 1.21.11.

## Build

Java 21 is required. Use the included Gradle wrapper:

```powershell
.\gradlew.bat build
```

## Credits

This addon includes code ported from other open-source projects:

- **LeavesHack** (GPL-3.0) - `PistonCrystal` (PushCrystal) and its Rotate system: `Rotation`, move-fix/keyboard/entity movement mixins, packet swing and sequenced placement helpers.
- **OpenHachimi** - `PistonCrystal`'s `PlaceEcho`-style placement echo rendering (echo math and default colours/timings), and the visual style of the custom RARA ClickGUI (gradient backdrop, floating category panels, gradient enabled rows, tooltips).
- **OpenBep** - `builder` (Ringmaster) placement via the Printer placement solver, context simulation, air-place executor, placement rotation bridge and silent hotbar/aim spoofing.
- **HunterBuddy 1.0.7** (GPL-3.0) — the `SpawnerFarm` category: `SpawnerDetector-RARA`, `arealoader-RARA`, `h-mine-RARA`, `auto-eat-sync-RARA`, `kill-aura-plus-RARA`, `AutoFlyingRegear-RARA`, `ElytraRecast-RARA`, `elytra-keeper-RARA`, `grim-scaffold-RARA`, `hotbar-refill-RARA`, `Pitch40-RARA`, `pitch40-classic-RARA`, `RocketFly-RARA`, `waypoint-follower-RARA`, and the `SpawnerFarm`, `SpawnerRun` and `SpawnerFarm Coverage` HUDs.
- **Tim** — `raidar` (Raidar), `builder` (Ringmaster), `bomber` (Detonova), `dungeon-assistant`, `scaffold` (Groundwork), `signbook` (Manuscript), `loot-lens` with its HUD and Autoopen, and the Skipper port inside `portal-skip-finder` with its Xaero highlighter.
- **HighwayGrief** — merges the former `ebounce-clogger` (Ebounce mode) and `highway-clogger` (highway Clogger mode) modules; auto-wither support was removed with the deleted `gooner-wither` module.
- **OpenBep's TridentFly** — the full `trident` port on 1.21.11.
- **kawaii-addon** - the animated `gif` HUD element (with added playback speed and random shuffle mode); the bundled GIFs are user-supplied animations (`America`, `exploit`, `frat-on-top-phoenix-anarchy`, `radar-atc`).
- **JJ's Tools** — `portal-print-detector` (Portal Print Detector), `portal-scraps` (Portal Scraps) and `rare-item-highlighter` (Rare Item Highlighter) with their ping/spawn-area/visited-chunk/seen-store helpers.
- **PlumbillerPublic** — `skin-flicker` (Skin Flicker) and `whisper-logger` (Whisper Logger), adapted to Meteor's settings/events and Yarn mappings.
- **Yamipublic** — `spin-bot` (SpinBot), adapted to Meteor's settings/events and the addon's silent rotation system.
- **Musheor** — `KekMine`, `kek-nuker`, `inv-cleaner` and `inv-manager` (Musheor Addon 1.7.3).
- **Christmas Gift** — `MaceKill`.
- **Meteor Client's BetterTab and standalone BetterTab (FySjutton)** — design inspiration for the `better-tab` HUD (columns, scale, ping colors, self/friend highlighting, gamemode tags and player ordering/filtering). The RARA implementation is written independently against Meteor's HUD API; no standalone BetterTab source code is copied or bundled, and its separate licence does not apply to this implementation.

## Licence

RARA Addon is distributed under the **GNU General Public License v3.0**. See [LICENSE](LICENSE) for the full text. Because it contains GPL-3.0 code, the addon and any binaries built from it must stay GPL-3.0.