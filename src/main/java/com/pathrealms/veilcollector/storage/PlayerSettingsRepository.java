// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.storage;

import java.io.File;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import com.pathrealms.veilcollector.filter.MaterialFilters;
import com.pathrealms.veilcollector.model.FilterMode;
import com.pathrealms.veilcollector.model.PlayerSettings;

public final class PlayerSettingsRepository {
    private final File dataFile;
    private final File temporaryFile;
    private final Logger logger;

    public PlayerSettingsRepository(File dataFolder, Logger logger) {
        this.dataFile = new File(dataFolder, "players.yml");
        this.temporaryFile = new File(dataFolder, "players.yml.tmp");
        this.logger = logger;
    }

    public Map<UUID, PlayerSettings> load() {
        Map<UUID, PlayerSettings> playerSettings = new HashMap<>();
        YamlConfiguration storedData = YamlConfiguration.loadConfiguration(dataFile);
        for (String id : storedData.getKeys(false)) {
            UUID uuid;
            try {
                uuid = UUID.fromString(id);
            } catch (IllegalArgumentException exception) {
                logger.warning("Ignoring invalid player data key: " + id);
                continue;
            }

            ConfigurationSection section = storedData.getConfigurationSection(id);
            if (section == null) {
                continue;
            }

            PlayerSettings settings = new PlayerSettings();
            settings.setEnabled(section.getBoolean("enabled", false));
            String mode = section.getString("mode", "whitelist");
            settings.setMode("blacklist".equalsIgnoreCase(mode) ? FilterMode.BLACKLIST : FilterMode.WHITELIST);
            for (String itemName : section.getStringList("items")) {
                Material material = MaterialFilters.parseItem(itemName);
                if (material == null) {
                    logger.warning("Ignoring invalid item '" + itemName + "' for player " + id);
                } else {
                    settings.getMaterials().add(material);
                }
            }
            playerSettings.put(uuid, settings);
        }
        return playerSettings;
    }

    public synchronized boolean save(UUID playerId, String playerName, PlayerSettings settings) {
        String path = playerId.toString();
        YamlConfiguration updatedData = YamlConfiguration.loadConfiguration(dataFile);
        updatedData.set(path + ".name", playerName);
        updatedData.set(path + ".enabled", settings.isEnabled());
        updatedData.set(path + ".mode", settings.getMode().name().toLowerCase(Locale.ROOT));
        updatedData.set(path + ".items", settings.getMaterials().stream()
                .map(Material::name).sorted().toList());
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
            logger.severe("Could not save player filters: " + exception.getMessage());
            try {
                Files.deleteIfExists(temporaryFile.toPath());
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
                logger.severe("Could not remove temporary player data file: "
                        + cleanupException.getMessage());
            }
            return false;
        }
    }
}
