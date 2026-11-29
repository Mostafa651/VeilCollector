// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector;

import java.io.File;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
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
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public final class VeilCollectorPlugin extends JavaPlugin
        implements Listener, CommandExecutor, TabCompleter {
    private static final Set<Material> ORES = EnumSet.of(
            Material.COAL, Material.COAL_ORE, Material.DEEPSLATE_COAL_ORE,
            Material.RAW_IRON, Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE,
            Material.IRON_INGOT,
            Material.RAW_COPPER, Material.COPPER_INGOT, Material.COPPER_ORE, Material.DEEPSLATE_COPPER_ORE,
            Material.RAW_GOLD, Material.GOLD_INGOT, Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE,
            Material.GOLD_NUGGET, Material.NETHER_GOLD_ORE,
            Material.REDSTONE, Material.REDSTONE_ORE, Material.DEEPSLATE_REDSTONE_ORE,
            Material.LAPIS_LAZULI, Material.LAPIS_ORE, Material.DEEPSLATE_LAPIS_ORE,
            Material.DIAMOND, Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE,
            Material.EMERALD, Material.EMERALD_ORE, Material.DEEPSLATE_EMERALD_ORE,
            Material.QUARTZ, Material.NETHER_QUARTZ_ORE, Material.ANCIENT_DEBRIS);
    private static final Set<Material> STONES = EnumSet.of(
            Material.STONE, Material.COBBLESTONE,
            Material.DEEPSLATE, Material.COBBLED_DEEPSLATE,
            Material.ANDESITE, Material.GRANITE, Material.DIORITE);

    private final Map<UUID, PlayerSettings> playerSettings = new HashMap<>();
    private File dataFile;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadPlayerData();
        getServer().getPluginManager().registerEvents(this, this);

        if (getCommand("vc") == null) {
            throw new IllegalStateException("vc command is missing from plugin.yml");
        }
        getCommand("vc").setExecutor(this);
        getCommand("vc").setTabCompleter(this);

        getLogger().info("VeilCollector v" + getDescription().getVersion() + " enabled.");
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onItemPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        PlayerSettings settings = playerSettings.get(player.getUniqueId());
        if (settings == null || !settings.enabled || settings.materials.isEmpty()) {
            return;
        }

        boolean listed = settings.materials.contains(event.getItem().getItemStack().getType());
        boolean shouldPickup = settings.mode == FilterMode.WHITELIST ? listed : !listed;
        if (!shouldPickup) {
            event.setCancelled(true);
        }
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
                Set<Material> previous = settings.materials.isEmpty()
                        ? EnumSet.noneOf(Material.class) : EnumSet.copyOf(settings.materials);
                settings.materials.clear();
                if (!savePlayerSettings(player, settings)) {
                    settings.materials.addAll(previous);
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
            return matching(settings.materials.stream()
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

        Set<Material> additions = preset(args[1]);
        if (additions == null) {
            Material material = parseItem(args[1]);
            if (material == null) {
                player.sendMessage(message("&cUnknown item. Use a Minecraft item name, like diamond or ancient_debris."));
                return;
            }
            additions = EnumSet.of(material);
        }

        Set<Material> addedMaterials = EnumSet.noneOf(Material.class);
        for (Material material : additions) {
            if (settings.materials.add(material)) {
                addedMaterials.add(material);
            }
        }
        int added = addedMaterials.size();
        if (!savePlayerSettings(player, settings)) {
            settings.materials.removeAll(addedMaterials);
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

        Set<Material> removals = preset(args[1]);
        if (removals == null) {
            Material material = parseItem(args[1]);
            if (material == null) {
                player.sendMessage(message("&cUnknown item. Use a Minecraft item name, like diamond or ancient_debris."));
                return;
            }
            removals = EnumSet.of(material);
        }

        Set<Material> removedMaterials = EnumSet.noneOf(Material.class);
        for (Material material : removals) {
            if (settings.materials.remove(material)) {
                removedMaterials.add(material);
            }
        }
        int removed = removedMaterials.size();
        if (!savePlayerSettings(player, settings)) {
            settings.materials.addAll(removedMaterials);
            player.sendMessage(message("&cCould not save your filter. Check the server log."));
            return;
        }
        player.sendMessage(message(removed == 0
                ? "&eNone of those items were in your filter list."
                : "&aRemoved &f" + removed + " &aitem type(s) from your filter."));
    }

    private void sendList(Player player, PlayerSettings settings) {
        player.sendMessage(message("&7Status: " + (settings.enabled ? "&aEnabled" : "&cDisabled")
                + " &8| &7Mode: &f" + settings.mode.name().toLowerCase(Locale.ROOT)));
        if (settings.materials.isEmpty()) {
            player.sendMessage(message("&7Your filter list is empty."));
            player.sendMessage(message("&eAn empty list means normal pickups; add an item to start filtering."));
            return;
        }

        String items = settings.materials.stream()
                .sorted(Comparator.comparing(Material::name))
                .map(material -> material.name().toLowerCase(Locale.ROOT))
                .reduce((first, second) -> first + "&7, &f" + second)
                .orElse("");
        player.sendMessage(message("&7Filter items (&f" + settings.materials.size() + "&7): &f" + items));
    }

    private void setEnabled(Player player, PlayerSettings settings, boolean enabled, int argumentCount) {
        if (argumentCount != 1) {
            player.sendMessage(message("&eUsage: /vc " + (enabled ? "enable" : "disable")));
            return;
        }
        boolean previous = settings.enabled;
        settings.enabled = enabled;
        if (!savePlayerSettings(player, settings)) {
            settings.enabled = previous;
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
        FilterMode previous = settings.mode;
        settings.mode = args[1].equalsIgnoreCase("whitelist") ? FilterMode.WHITELIST : FilterMode.BLACKLIST;
        if (!savePlayerSettings(player, settings)) {
            settings.mode = previous;
            player.sendMessage(message("&cCould not save your settings. Check the server log."));
            return;
        }
        player.sendMessage(message("&aFilter mode set to &f"
                + settings.mode.name().toLowerCase(Locale.ROOT) + "&a."));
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
        String path = player.getUniqueId().toString();
        YamlConfiguration updatedData = YamlConfiguration.loadConfiguration(dataFile);
        updatedData.set(path + ".name", player.getName());
        updatedData.set(path + ".enabled", settings.enabled);
        updatedData.set(path + ".mode", settings.mode.name().toLowerCase(Locale.ROOT));
        updatedData.set(path + ".items", settings.materials.stream()
                .map(material -> material.name()).sorted().toList());
        File temporaryFile = new File(getDataFolder(), "players.yml.tmp");
        try {
            updatedData.save(temporaryFile);
            try {
                Files.move(temporaryFile.toPath(), dataFile.toPath(),
                        StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryFile.toPath(), dataFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException exception) {
            getLogger().severe("Could not save player filters: " + exception.getMessage());
            try {
                Files.deleteIfExists(temporaryFile.toPath());
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
                getLogger().severe("Could not remove temporary player data file: "
                        + cleanupException.getMessage());
            }
            return false;
        }
    }

    private void loadPlayerData() {
        dataFile = new File(getDataFolder(), "players.yml");
        YamlConfiguration storedData = YamlConfiguration.loadConfiguration(dataFile);
        for (String id : storedData.getKeys(false)) {
            UUID uuid;
            try {
                uuid = UUID.fromString(id);
            } catch (IllegalArgumentException exception) {
                getLogger().warning("Ignoring invalid player data key: " + id);
                continue;
            }

            ConfigurationSection section = storedData.getConfigurationSection(id);
            if (section == null) {
                continue;
            }
            PlayerSettings settings = new PlayerSettings();
            settings.enabled = section.getBoolean("enabled", false);
            String mode = section.getString("mode", "whitelist");
            settings.mode = "blacklist".equalsIgnoreCase(mode) ? FilterMode.BLACKLIST : FilterMode.WHITELIST;
            for (String itemName : section.getStringList("items")) {
                Material material = parseItem(itemName);
                if (material == null) {
                    getLogger().warning("Ignoring invalid item '" + itemName + "' for player " + id);
                } else {
                    settings.materials.add(material);
                }
            }
            playerSettings.put(uuid, settings);
        }
    }

    private Set<Material> preset(String name) {
        return switch (name.toLowerCase(Locale.ROOT)) {
            case "ore", "ores" -> ORES;
            case "stones" -> STONES;
            default -> null;
        };
    }

    private Material parseItem(String name) {
        String normalized = name.trim().toLowerCase(Locale.ROOT).replace("minecraft:", "")
                .replace(' ', '_').replace('-', '_');
        Material material = Material.matchMaterial(normalized);
        return material != null && material.isItem() && !material.isAir() ? material : null;
    }

    private List<String> matching(List<String> values, String input) {
        String prefix = input.toLowerCase(Locale.ROOT);
        return values.stream().filter(value -> value.startsWith(prefix)).sorted().toList();
    }

    private String message(String text) {
        String prefix = getConfig().getString("messages.prefix", "&8[&bVeilCollector&8] &r");
        return ChatColor.translateAlternateColorCodes('&', prefix + text);
    }

    private enum FilterMode {
        WHITELIST,
        BLACKLIST
    }

    private static final class PlayerSettings {
        private boolean enabled;
        private FilterMode mode = FilterMode.WHITELIST;
        private final Set<Material> materials = EnumSet.noneOf(Material.class);
    }
}
