// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.command;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import com.pathrealms.veilcollector.filter.MaterialFilters;
import com.pathrealms.veilcollector.model.FilterMode;
import com.pathrealms.veilcollector.model.PlayerSettings;
import com.pathrealms.veilcollector.storage.PlayerSettingsRepository;

public final class VeilCollectorCommand implements CommandExecutor, TabCompleter {
    private final JavaPlugin plugin;
    private final Map<UUID, PlayerSettings> playerSettings;
    private final PlayerSettingsRepository repository;

    public VeilCollectorCommand(
            JavaPlugin plugin,
            Map<UUID, PlayerSettings> playerSettings,
            PlayerSettingsRepository repository) {
        this.plugin = plugin;
        this.playerSettings = playerSettings;
        this.repository = repository;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(message("&cThis command can only be used by a player."));
            return true;
        }
        if (!player.hasPermission("veilcollector.use")) {
            player.sendMessage(message("&cYou don't have permission to use VeilCollector."));
            return true;
        }
        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        PlayerSettings settings = settingsFor(player);
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "add" -> addMaterials(player, settings, args);
            case "remove" -> removeMaterials(player, settings, args);
            case "list" -> sendList(player, settings);
            case "clear" -> {
                if (args.length != 1) {
                    player.sendMessage(message("&eUsage: /vc clear"));
                    return true;
                }
                Set<Material> previous = settings.getMaterials().isEmpty()
                        ? EnumSet.noneOf(Material.class) : EnumSet.copyOf(settings.getMaterials());
                settings.getMaterials().clear();
                if (!savePlayerSettings(player, settings)) {
                    settings.getMaterials().addAll(previous);
                    player.sendMessage(message("&cCould not save your filter. Check the server log."));
                    return true;
                }
                player.sendMessage(message("&aYour filter list is now empty."));
            }
            case "enable" -> setEnabled(player, settings, true, args.length);
            case "disable" -> setEnabled(player, settings, false, args.length);
            case "mode" -> setMode(player, settings, args);
            default -> sendHelp(player);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return matching(List.of("add", "remove", "list", "clear", "enable", "disable", "mode"), args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("add")) {
            List<String> suggestions = new ArrayList<>(List.of("ore", "ores", "stones"));
            for (Material material : Material.values()) {
                if (material.isItem() && !material.isAir()) {
                    suggestions.add(material.name().toLowerCase(Locale.ROOT));
                }
            }
            return matching(suggestions, args[1]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("remove") && sender instanceof Player player) {
            PlayerSettings settings = playerSettings.get(player.getUniqueId());
            if (settings == null) {
                return List.of();
            }
            return matching(settings.getMaterials().stream()
                    .map(material -> material.name().toLowerCase(Locale.ROOT)).toList(), args[1]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("mode")) {
            return matching(List.of("whitelist", "blacklist"), args[1]);
        }
        return List.of();
    }

    private void addMaterials(Player player, PlayerSettings settings, String[] args) {
        if (args.length != 2) {
            player.sendMessage(message("&eUsage: /vc add <item|ore|ores|stones>"));
            return;
        }

        Set<Material> additions = MaterialFilters.preset(args[1]);
        if (additions == null) {
            Material material = MaterialFilters.parseItem(args[1]);
            if (material == null) {
                player.sendMessage(message("&cUnknown item. Use a Minecraft item name, like diamond or ancient_debris."));
                return;
            }
            additions = EnumSet.of(material);
        }

        Set<Material> addedMaterials = EnumSet.noneOf(Material.class);
        for (Material material : additions) {
            if (settings.getMaterials().add(material)) {
                addedMaterials.add(material);
            }
        }
        int added = addedMaterials.size();
        if (!savePlayerSettings(player, settings)) {
            settings.getMaterials().removeAll(addedMaterials);
            player.sendMessage(message("&cCould not save your filter. Check the server log."));
            return;
        }
        player.sendMessage(message(added == 0
                ? "&eThose items are already in your filter list."
                : "&aAdded &f" + added + " &aitem type(s) to your filter."));
    }

    private void removeMaterials(Player player, PlayerSettings settings, String[] args) {
        if (args.length != 2) {
            player.sendMessage(message("&eUsage: /vc remove <item|ore|ores|stones>"));
            return;
        }

        Set<Material> removals = MaterialFilters.preset(args[1]);
        if (removals == null) {
            Material material = MaterialFilters.parseItem(args[1]);
            if (material == null) {
                player.sendMessage(message("&cUnknown item. Use a Minecraft item name, like diamond or ancient_debris."));
                return;
            }
            removals = EnumSet.of(material);
        }

        Set<Material> removedMaterials = EnumSet.noneOf(Material.class);
        for (Material material : removals) {
            if (settings.getMaterials().remove(material)) {
                removedMaterials.add(material);
            }
        }
        int removed = removedMaterials.size();
        if (!savePlayerSettings(player, settings)) {
            settings.getMaterials().addAll(removedMaterials);
            player.sendMessage(message("&cCould not save your filter. Check the server log."));
            return;
        }
        player.sendMessage(message(removed == 0
                ? "&eNone of those items were in your filter list."
                : "&aRemoved &f" + removed + " &aitem type(s) from your filter."));
    }

    private void sendList(Player player, PlayerSettings settings) {
        player.sendMessage(message("&7Status: " + (settings.isEnabled() ? "&aEnabled" : "&cDisabled")
                + " &8| &7Mode: &f" + settings.getMode().name().toLowerCase(Locale.ROOT)));
        if (settings.getMaterials().isEmpty()) {
            player.sendMessage(message("&7Your filter list is empty."));
            player.sendMessage(message("&eAn empty list means normal pickups; add an item to start filtering."));
            return;
        }

        String items = settings.getMaterials().stream()
                .sorted(Comparator.comparing(Material::name))
                .map(material -> material.name().toLowerCase(Locale.ROOT))
                .reduce((first, second) -> first + "&7, &f" + second)
                .orElse("");
        player.sendMessage(message("&7Filter items (&f" + settings.getMaterials().size() + "&7): &f" + items));
    }

    private void setEnabled(Player player, PlayerSettings settings, boolean enabled, int argumentCount) {
        if (argumentCount != 1) {
            player.sendMessage(message("&eUsage: /vc " + (enabled ? "enable" : "disable")));
            return;
        }
        boolean previous = settings.isEnabled();
        settings.setEnabled(enabled);
        if (!savePlayerSettings(player, settings)) {
            settings.setEnabled(previous);
            player.sendMessage(message("&cCould not save your settings. Check the server log."));
            return;
        }
        player.sendMessage(message(enabled
                ? "&aVeilCollector is enabled."
                : "&eVeilCollector is disabled; pickups are back to normal."));
    }

    private void setMode(Player player, PlayerSettings settings, String[] args) {
        if (args.length != 2
                || !(args[1].equalsIgnoreCase("whitelist") || args[1].equalsIgnoreCase("blacklist"))) {
            player.sendMessage(message("&eUsage: /vc mode <whitelist|blacklist>"));
            return;
        }
        FilterMode previous = settings.getMode();
        settings.setMode(args[1].equalsIgnoreCase("whitelist") ? FilterMode.WHITELIST : FilterMode.BLACKLIST);
        if (!savePlayerSettings(player, settings)) {
            settings.setMode(previous);
            player.sendMessage(message("&cCould not save your settings. Check the server log."));
            return;
        }
        player.sendMessage(message("&aFilter mode set to &f"
                + settings.getMode().name().toLowerCase(Locale.ROOT) + "&a."));
    }

    private void sendHelp(Player player) {
        player.sendMessage(message("&b&lVeilCollector &7commands"));
        player.sendMessage(message("&f/vc add <item|ore|ores|stones> &7- add items to your filter"));
        player.sendMessage(message("&f/vc remove <item|ore|ores|stones> &7- remove items from your filter"));
        player.sendMessage(message("&f/vc list &7- show status, mode, and filter"));
        player.sendMessage(message("&f/vc clear &7- empty your filter"));
        player.sendMessage(message("&f/vc enable|disable &7- toggle filtering"));
        player.sendMessage(message("&f/vc mode <whitelist|blacklist> &7- choose how the list is used"));
    }

    private PlayerSettings settingsFor(Player player) {
        return playerSettings.computeIfAbsent(player.getUniqueId(), ignored -> new PlayerSettings());
    }

    private boolean savePlayerSettings(Player player, PlayerSettings settings) {
        return repository.save(player.getUniqueId(), player.getName(), settings);
    }

    private List<String> matching(List<String> values, String input) {
        String prefix = input.toLowerCase(Locale.ROOT);
        return values.stream().filter(value -> value.startsWith(prefix)).sorted().toList();
    }

    private String message(String text) {
        String prefix = plugin.getConfig().getString("messages.prefix", "&8[&bVeilCollector&8] &r");
        return ChatColor.translateAlternateColorCodes('&', prefix + text);
    }
}
