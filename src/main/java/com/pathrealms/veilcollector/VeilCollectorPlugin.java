// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import com.pathrealms.veilcollector.command.VeilCollectorCommand;
import com.pathrealms.veilcollector.listener.PickupFilterListener;
import com.pathrealms.veilcollector.model.PlayerSettings;
import com.pathrealms.veilcollector.storage.PlayerSettingsRepository;

public final class VeilCollectorPlugin extends JavaPlugin {
    @Override
    public void onEnable() {
        saveDefaultConfig();

        Map<UUID, PlayerSettings> playerSettings = new HashMap<>();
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
}
