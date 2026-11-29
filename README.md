# VeilCollector

VeilCollector is MineCraft plugin that lets each player filter dropped-item pickups. Keep the drops you want and leave the rest on the ground.

## Features

- Per-player whitelist and blacklist filters.
- Add individual Minecraft items or use `/vc add ores` and `/vc add stones`.
- Filter preferences persist across restarts.
- Empty filter lists leave pickups unchanged, even while the plugin is enabled.
- Event-driven pickup filtering; no repeating scans of nearby item entities.
- Tab completion for commands and item names.

[Report a bug or request a feature](https://github.com/Mostafa651/VeilCollector/issues)

## Preview

<img width="800" height="450" alt="2026-11-2902-42-02-ezgif com-video-to-gif-converter" src="https://github.com/user-attachments/assets/e91f2bf7-f050-40d4-ba95-84e13d39a5a1" />

## Commands

- `/vc add <item|ore|ores|stones>` adds an item or preset to your filter.
- `/vc remove <item|ore|ores|stones>` removes an item or preset from your filter.
- `/vc list` shows your enabled state, mode, and filter items.
- `/vc clear` empties your filter list.
- `/vc enable` and `/vc disable` toggle filtering.
- `/vc mode whitelist` picks up only listed items.
- `/vc mode blacklist` picks up everything except listed items.
- `/veilcollector` and `/veilcollect` are aliases for `/vc`.

The `veilcollector.use` permission defaults to everyone. Filtering is disabled for players until they enable it

Item names are case-insensitive and accept spaces, hyphens, and an optional `minecraft:` prefix. For example, `/vc add ancient_debris`, `/vc add ore`, and `/vc add ores` are supported. The ore preset includes common ore blocks and drops such as raw metals, ingots, redstone, lapis, diamonds, emeralds, quartz, and ancient debris. The stones preset includes stone, cobblestone, deepslate, cobbled deepslate, andesite, granite, and diorite.

## Compatibility

- Minecraft versions: 1.21.11 through 26.3 inclusive. Versions newer than 26.3 may load, but are not tested and are not guaranteed to work. Versions older than 1.21.11 are unsupported.
- Server software: Paper is the primary target. Purpur and Folia are recognized as Paper-family servers; Folia is declared as supported, but has not been validated on a live Folia server. Spigot and other implementations are unverified.
- Java: Java 21 or newer is required for the plugin build. Paper 26.1 and newer require Java 25 to run the server.
- Fabric, Forge, NeoForge, and vanilla Minecraft are not supported; they need a separate mod implementation or a plugin-capable server.
