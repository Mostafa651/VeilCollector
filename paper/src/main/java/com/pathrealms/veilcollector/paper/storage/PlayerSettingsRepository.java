// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.paper.storage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.logging.Logger;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import com.pathrealms.veilcollector.model.FilterMode;
import com.pathrealms.veilcollector.model.PlayerSettings;
import com.pathrealms.veilcollector.paper.filter.MaterialFilters;
import com.pathrealms.veilcollector.paper.scheduler.PluginAsyncExecutor;
import com.pathrealms.veilcollector.storage.AtomicFileWriter;
import com.pathrealms.veilcollector.storage.PlayerDataRecord;

/**
 * Loads and atomically persists player filter settings to {@code players.yml}.
 */
public final class PlayerSettingsRepository {
    private final File dataFile;
    private final Path dataPath;
    private final Path temporaryPath;
    private final Logger logger;
    private final PluginAsyncExecutor asyncExecutor;
    private final Object fileLock = new Object();

    public PlayerSettingsRepository(File dataFolder, Logger logger, PluginAsyncExecutor asyncExecutor) {
        this.dataFile = new File(dataFolder, "players.yml");
        this.dataPath = dataFile.toPath();
        this.temporaryPath = new File(dataFolder, "players.yml.tmp").toPath();
        this.logger = logger;
        this.asyncExecutor = asyncExecutor;
    }

    public Map<UUID, PlayerSettings> load() {
        synchronized (fileLock) {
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
                settings.setMode(FilterMode.fromString(section.getString("mode"), FilterMode.WHITELIST));
                for (String itemName : section.getStringList("items")) {
                    Material material = MaterialFilters.parseItem(itemName);
                    if (material == null) {
                        logger.warning("Ignoring invalid item '" + itemName + "' for player " + id);
                    } else {
                        settings.addItem(MaterialFilters.toItemId(material));
                    }
                }
                playerSettings.put(uuid, settings);
            }
            return playerSettings;
        }
    }

    public void saveAsync(PlayerDataRecord record, Consumer<Boolean> callback) {
        asyncExecutor.runAsync(() -> {
            boolean saved = saveSync(record);
            if (callback != null) {
                callback.accept(saved);
            }
        });
    }

    public boolean saveSync(PlayerDataRecord record) {
        synchronized (fileLock) {
            String path = record.playerId().toString();
            YamlConfiguration updatedData = YamlConfiguration.loadConfiguration(dataFile);
            updatedData.set(path + ".name", record.playerName());
            updatedData.set(path + ".enabled", record.enabled());
            updatedData.set(path + ".mode", record.mode().id());
            updatedData.set(path + ".items", record.items());
            try {
                AtomicFileWriter.writeUtf8(dataPath, temporaryPath, updatedData.saveToString());
                return true;
            } catch (IOException exception) {
                logger.severe("Could not save player filters: " + exception.getMessage());
                return false;
            }
        }
    }
}
