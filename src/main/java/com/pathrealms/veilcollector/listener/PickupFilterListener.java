// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.listener;

import java.util.Map;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;

import com.pathrealms.veilcollector.model.FilterMode;
import com.pathrealms.veilcollector.model.PlayerSettings;

public final class PickupFilterListener implements Listener {
    private final Map<UUID, PlayerSettings> playerSettings;

    public PickupFilterListener(Map<UUID, PlayerSettings> playerSettings) {
        this.playerSettings = playerSettings;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onItemPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        PlayerSettings settings = playerSettings.get(player.getUniqueId());
        if (settings == null || !settings.isEnabled() || settings.getMaterials().isEmpty()) {
            return;
        }

        boolean listed = settings.getMaterials().contains(event.getItem().getItemStack().getType());
        boolean shouldPickup = settings.getMode() == FilterMode.WHITELIST ? listed : !listed;
        if (!shouldPickup) {
            event.setCancelled(true);
        }
    }
}
