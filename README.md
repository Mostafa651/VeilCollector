# VeilCollector

[![License: AGPL-3.0-only](https://img.shields.io/badge/License-AGPL--3.0-only-blue.svg)](LICENSE)

VeilCollector is a lightweight Paper plugin that lets each player filter dropped-item pickups. Keep the drops you want and leave the rest on the ground.

## Features

- Per-player whitelist and blacklist filters.
- Add individual Minecraft items or use `/vc add ores` and `/vc add stones`.
- Filter preferences persist across restarts.
- Empty filter lists leave pickups unchanged, even while the plugin is enabled.
- Event-driven pickup filtering; no repeating scans of nearby item entities.
- Tab completion for commands and item names.

Designed for Paper 26.2 and Java 25.

[Source code](https://github.com/Mostafa651/VeilCollector) · [Report a bug or request a feature](https://github.com/Mostafa651/VeilCollector/issues)

## Commands

- `/vc add <item|ore|ores|stones>` adds an item or preset to your filter.
- `/vc remove <item|ore|ores|stones>` removes an item or preset from your filter.
- `/vc list` shows your enabled state, mode, and filter items.
- `/vc clear` empties your filter list.
- `/vc enable` and `/vc disable` toggle filtering.
- `/vc mode whitelist` picks up only listed items.
- `/vc mode blacklist` picks up everything except listed items.
- `/veilcollector` and `/veilcollect` are aliases for `/vc`.

The `veilcollector.use` permission defaults to everyone. Filtering is disabled for players until they enable it. Per-player settings are saved in `plugins/VeilCollector/players.yml`.

Item names are case-insensitive and accept spaces, hyphens, and an optional `minecraft:` prefix. For example, `/vc add ancient_debris`, `/vc add ore`, and `/vc add ores` are supported. The ore preset includes common ore blocks and drops such as raw metals, ingots, redstone, lapis, diamonds, emeralds, quartz, and ancient debris. The stones preset includes stone, cobblestone, deepslate, cobbled deepslate, andesite, granite, and diorite.

## Build

Requirements: Java 25 and Maven.

```sh
mvn package
```

The plugin jar is created at `target/VeilCollector-1.0.0.jar`. Install it in the server's `plugins` directory and restart Paper.

## License

VeilCollector is licensed under the GNU Affero General Public License, version 3 only. See [LICENSE](LICENSE). The license identifier is `AGPL-3.0-only`.

Paper API is provided at build time and is not bundled into the plugin jar.
