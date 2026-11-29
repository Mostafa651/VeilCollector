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
<img width="426" height="240" alt="VeilCollector" src="https://github.com/user-attachments/assets/c54fec3f-de98-4ad3-aae3-5fdd9dd7ffc5" />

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
