# VeilCollector

VeilCollector is a Paper plugin that lets each player filter dropped-item pickups. Keep the drops you want and leave the rest on the ground.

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

The `veilcollector.use` permission defaults to everyone. Filtering is disabled for players until they enable it.

Item names are case-insensitive and accept spaces, hyphens, and an optional `minecraft:` prefix. For example, `/vc add ancient_debris`, `/vc add ore`, and `/vc add ores` are supported. The ore preset includes common ore blocks and drops such as raw metals, ingots, redstone, lapis, diamonds, emeralds, quartz, and ancient debris. The stones preset includes stone, cobblestone, deepslate, cobbled deepslate, andesite, granite, and diorite.

## Project structure

```text
src/main/java/com/pathrealms/veilcollector/
  VeilCollectorPlugin.java           Plugin lifecycle and wiring
  command/VeilCollectorCommand.java  /vc commands and tab completion
  filter/MaterialFilters.java        Item parsing and ore/stone presets
  listener/PickupFilterListener.java Pickup event filtering
  model/                               FilterMode and PlayerSettings
  storage/                             PlayerSettingsRepository
src/main/resources/
  plugin.yml                           Plugin entry point and command metadata
  config.yml                           Configurable message prefix
```

## Build

Requires Java 25 and Maven. Build the plugin with:

```sh
mvn package
```

The plugin jar is created at `target/VeilCollector-1.0.0.jar`. Install it in the server's `plugins` directory and restart Paper.
