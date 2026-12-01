// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.paper.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import com.pathrealms.veilcollector.VeilCollectorConstants;
import com.pathrealms.veilcollector.model.FilterMode;
import com.pathrealms.veilcollector.model.PlayerSettings;
import com.pathrealms.veilcollector.paper.filter.MaterialFilters;
import com.pathrealms.veilcollector.paper.storage.PlayerSettingsRepository;
import com.pathrealms.veilcollector.storage.PlayerDataRecord;

/**
 * Handles {@code /vc} player commands and tab completion.
 */
public final class VeilCollectorCommand implements CommandExecutor, TabCompleter {
    private final Map<UUID, PlayerSettings> playerSettings;
    private final PlayerSettingsRepository repository;
    private final MessageFormatter messages;

    public VeilCollectorCommand(
            Map<UUID, PlayerSettings> playerSettings,
            PlayerSettingsRepository repository,
            MessageFormatter messages) {
        this.playerSettings = playerSettings;
        this.repository = repository;
        this.messages = messages;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            messages.send(sender, "&cThis command can only be used by a player.");
            return true;
        }
        if (!player.hasPermission(VeilCollectorConstants.USE_PERMISSION)) {
            messages.send(player, "&cYou don't have permission to use VeilCollector.");
            return true;
        }
        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        PlayerSettings settings = settingsFor(player);
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "add" -> modifyMaterials(player, settings, args, true);
            case "remove" -> modifyMaterials(player, settings, args, false);
            case "list" -> sendList(player, settings);
            case "clear" -> clearMaterials(player, settings, args);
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
                if (MaterialFilters.isFilterableItem(material)) {
                    suggestions.add(MaterialFilters.toItemId(material));
                }
            }
            return matching(suggestions, args[1]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("remove") && sender instanceof Player player) {
            PlayerSettings settings = playerSettings.get(player.getUniqueId());
            if (settings == null) {
                return List.of();
            }
            return matching(settings.snapshotItemIds(), args[1]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("mode")) {
            return matching(List.of("whitelist", "blacklist"), args[1]);
        }
        return List.of();
    }

    private void modifyMaterials(Player player, PlayerSettings settings, String[] args, boolean add) {
        String action = add ? "add" : "remove";
        if (args.length != 2) {
            messages.send(player, "&eUsage: /vc " + action + " <item|ore|ores|stones>");
            return;
        }

        List<String> targets = resolveItemIds(args[1]);
        if (targets == null) {
            messages.send(player, "&cUnknown item. Use a Minecraft item name, like diamond or ancient_debris.");
            return;
        }

        int changed = add ? settings.addItems(targets).size() : settings.removeItems(targets).size();
        if (changed == 0) {
            messages.send(player, add
                    ? "&eThose items are already in your filter list."
                    : "&eNone of those items were in your filter list.");
            return;
        }

        persistAsync(player, settings);
        messages.send(player, add
                ? "&aAdded &f" + changed + " &aitem type(s) to your filter."
                : "&aRemoved &f" + changed + " &aitem type(s) from your filter.");
    }

    private List<String> resolveItemIds(String input) {
        Set<Material> preset = MaterialFilters.preset(input);
        if (preset != null) {
            return preset.stream().map(MaterialFilters::toItemId).toList();
        }
        Material material = MaterialFilters.parseItem(input);
        return material != null ? List.of(MaterialFilters.toItemId(material)) : null;
    }

    private void clearMaterials(Player player, PlayerSettings settings, String[] args) {
        if (args.length != 1) {
            messages.send(player, "&eUsage: /vc clear");
            return;
        }
        settings.clearItems();
        persistAsync(player, settings);
        messages.send(player, "&aYour filter list is now empty.");
    }

    private void sendList(Player player, PlayerSettings settings) {
        messages.send(player, "&7Status: " + (settings.isEnabled() ? "&aEnabled" : "&cDisabled")
                + " &8| &7Mode: &f" + settings.getMode().id());
        List<String> snapshot = settings.snapshotItemIds();
        if (snapshot.isEmpty()) {
            messages.send(player, "&7Your filter list is empty.");
            messages.send(player, "&eAn empty list means normal pickups; add an item to start filtering.");
            return;
        }

        String items = String.join("&7, &f", snapshot);
        messages.send(player, "&7Filter items (&f" + snapshot.size() + "&7): &f" + items);
    }

    private void setEnabled(Player player, PlayerSettings settings, boolean enabled, int argumentCount) {
        if (argumentCount != 1) {
            messages.send(player, "&eUsage: /vc " + (enabled ? "enable" : "disable"));
            return;
        }
        settings.setEnabled(enabled);
        persistAsync(player, settings);
        messages.send(player, enabled
                ? "&aVeilCollector is enabled."
                : "&eVeilCollector is disabled; pickups are back to normal.");
    }

    private void setMode(Player player, PlayerSettings settings, String[] args) {
        FilterMode mode = args.length == 2 ? FilterMode.parse(args[1]) : null;
        if (mode == null) {
            messages.send(player, "&eUsage: /vc mode <whitelist|blacklist>");
            return;
        }
        settings.setMode(mode);
        persistAsync(player, settings);
        messages.send(player, "&aFilter mode set to &f" + mode.id() + "&a.");
    }

    private void sendHelp(Player player) {
        messages.send(player, "&b&lVeilCollector &7commands");
        messages.send(player, "&f/vc add <item|ore|ores|stones> &7- add items to your filter");
        messages.send(player, "&f/vc remove <item|ore|ores|stones> &7- remove items from your filter");
        messages.send(player, "&f/vc list &7- show status, mode, and filter");
        messages.send(player, "&f/vc clear &7- empty your filter");
        messages.send(player, "&f/vc enable|disable &7- toggle filtering");
        messages.send(player, "&f/vc mode <whitelist|blacklist> &7- choose how the list is used");
    }

    private PlayerSettings settingsFor(Player player) {
        return playerSettings.computeIfAbsent(player.getUniqueId(), ignored -> new PlayerSettings());
    }

    private void persistAsync(Player player, PlayerSettings settings) {
        PlayerDataRecord snapshot = PlayerDataRecord.fromSettings(player.getUniqueId(), player.getName(), settings);
        repository.saveAsync(snapshot, null);
    }

    private List<String> matching(List<String> values, String input) {
        String prefix = input.toLowerCase(Locale.ROOT);
        return values.stream().filter(value -> value.startsWith(prefix)).sorted().toList();
    }
}
