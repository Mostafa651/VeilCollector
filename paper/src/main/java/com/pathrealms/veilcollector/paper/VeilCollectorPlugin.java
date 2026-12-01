// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.paper;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import com.pathrealms.veilcollector.VeilCollectorConstants;
import com.pathrealms.veilcollector.compat.ServerCompatibility;
import com.pathrealms.veilcollector.model.PlayerSettings;
import com.pathrealms.veilcollector.paper.command.MessageFormatter;
import com.pathrealms.veilcollector.paper.command.VeilCollectorCommand;
import com.pathrealms.veilcollector.paper.compat.PlatformVersionDetector;
import com.pathrealms.veilcollector.paper.listener.PickupFilterListener;
import com.pathrealms.veilcollector.paper.scheduler.PluginAsyncExecutor;
import com.pathrealms.veilcollector.paper.storage.PlayerSettingsRepository;

/**
 * Paper, Purpur, Folia, and Spigot/Bukkit plugin entry point for VeilCollector.
 */
public final class VeilCollectorPlugin extends JavaPlugin {
    private static final long SHUTDOWN_FLUSH_TIMEOUT_MS = 3000L;

    private PluginAsyncExecutor asyncExecutor;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (!checkServerCompatibility()) {
            return;
        }

        this.asyncExecutor = new PluginAsyncExecutor(this);
        Map<UUID, PlayerSettings> playerSettings = new ConcurrentHashMap<>();
        PlayerSettingsRepository repository = new PlayerSettingsRepository(getDataFolder(), getLogger(), asyncExecutor);
        playerSettings.putAll(repository.load());

        getServer().getPluginManager().registerEvents(new PickupFilterListener(playerSettings), this);

        PluginCommand command = getCommand("vc");
        if (command == null) {
            throw new IllegalStateException("vc command is missing from plugin.yml");
        }
        VeilCollectorCommand executor = new VeilCollectorCommand(
                playerSettings, repository, new MessageFormatter(this));
        command.setExecutor(executor);
        command.setTabCompleter(executor);

        getLogger().info("VeilCollector v" + getDescription().getVersion() + " enabled.");
    }

    @Override
    public void onDisable() {
        if (asyncExecutor != null) {
            asyncExecutor.awaitPending(SHUTDOWN_FLUSH_TIMEOUT_MS);
        }
    }

    private boolean checkServerCompatibility() {
        String serverName = Bukkit.getName();
        String minecraftVersion = PlatformVersionDetector.detectMinecraftVersion();
        ServerCompatibility.VersionStatus status = ServerCompatibility.checkVersion(
                minecraftVersion,
                VeilCollectorConstants.MINIMUM_VERSION,
                VeilCollectorConstants.MAXIMUM_TESTED_VERSION);

        if (status == ServerCompatibility.VersionStatus.TOO_OLD) {
            getLogger().severe("Minecraft version " + minecraftVersion + " is unsupported. Minimum required version is "
                    + VeilCollectorConstants.MINIMUM_VERSION + ".");
            getServer().getPluginManager().disablePlugin(this);
            return false;
        }
        if (status == ServerCompatibility.VersionStatus.NEWER_THAN_TESTED) {
            getLogger().warning("Minecraft version " + minecraftVersion + " is newer than tested maximum "
                    + VeilCollectorConstants.MAXIMUM_TESTED_VERSION + ".");
        } else if (status == ServerCompatibility.VersionStatus.UNKNOWN) {
            getLogger().warning("Unable to determine Minecraft version '" + minecraftVersion + "'.");
        } else {
            getLogger().info("Minecraft " + minecraftVersion + " is within the supported range "
                    + VeilCollectorConstants.MINIMUM_VERSION + " to "
                    + VeilCollectorConstants.MAXIMUM_TESTED_VERSION + ".");
        }

        ServerCompatibility.ServerFamily family = ServerCompatibility.serverFamily(serverName);
        if (family == ServerCompatibility.ServerFamily.UNVERIFIED) {
            getLogger().info("Detected server software: " + serverName + ".");
        } else {
            getLogger().info("Detected " + family.displayName() + " server.");
        }
        return true;
    }
}
