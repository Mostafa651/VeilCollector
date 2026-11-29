// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import com.pathrealms.veilcollector.command.VeilCollectorCommand;
import com.pathrealms.veilcollector.compat.ServerCompatibility;
import com.pathrealms.veilcollector.listener.PickupFilterListener;
import com.pathrealms.veilcollector.model.PlayerSettings;
import com.pathrealms.veilcollector.storage.PlayerSettingsRepository;

public final class VeilCollectorPlugin extends JavaPlugin {
    private static final String MINIMUM_VERSION = "1.21.11";
    private static final String MAXIMUM_TESTED_VERSION = "26.3";

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (!checkServerCompatibility()) {
            return;
        }

        Map<UUID, PlayerSettings> playerSettings = new ConcurrentHashMap<>();
        PlayerSettingsRepository repository = new PlayerSettingsRepository(getDataFolder(), getLogger());
        playerSettings.putAll(repository.load());

        getServer().getPluginManager().registerEvents(new PickupFilterListener(playerSettings), this);

        PluginCommand command = getCommand("vc");
        if (command == null) {
            throw new IllegalStateException("vc command is missing from plugin.yml");
        }
        VeilCollectorCommand executor = new VeilCollectorCommand(this, playerSettings, repository);
        command.setExecutor(executor);
        command.setTabCompleter(executor);

        getLogger().info("VeilCollector v" + getDescription().getVersion() + " enabled.");
    }

    private boolean checkServerCompatibility() {
        String serverName = Bukkit.getName();
        String minecraftVersion = Bukkit.getMinecraftVersion();
        ServerCompatibility.VersionStatus status = ServerCompatibility.checkVersion(
                minecraftVersion, MINIMUM_VERSION, MAXIMUM_TESTED_VERSION);

        if (status == ServerCompatibility.VersionStatus.TOO_OLD) {
            getLogger().severe("Minecraft " + minecraftVersion + " is below the minimum supported version "
                    + MINIMUM_VERSION + ". Install a supported server version.");
            getServer().getPluginManager().disablePlugin(this);
            return false;
        }
        if (status == ServerCompatibility.VersionStatus.NEWER_THAN_TESTED) {
            getLogger().warning("Minecraft " + minecraftVersion + " is newer than the latest tested version "
                    + MAXIMUM_TESTED_VERSION + ". Check for a VeilCollector update; compatibility is not guaranteed.");
        } else if (status == ServerCompatibility.VersionStatus.UNKNOWN) {
            getLogger().warning("Could not determine Minecraft version '" + minecraftVersion
                    + "'. Compatibility is not confirmed.");
        } else {
            getLogger().info("Minecraft " + minecraftVersion + " is within the supported range "
                    + MINIMUM_VERSION + " to " + MAXIMUM_TESTED_VERSION + ".");
        }

        ServerCompatibility.ServerFamily family = ServerCompatibility.serverFamily(serverName);
        if (family == ServerCompatibility.ServerFamily.UNVERIFIED) {
            getLogger().warning("Server software '" + serverName
                    + "' is not in the tested Paper/Purpur/Folia family. Plugin compatibility is not guaranteed.");
        } else {
            getLogger().info("Detected " + family.displayName() + " server.");
        }
        return true;
    }
}
