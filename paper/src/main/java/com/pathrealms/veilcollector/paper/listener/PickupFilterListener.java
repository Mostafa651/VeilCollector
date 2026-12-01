// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.paper.listener;

import java.util.Map;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;

import com.pathrealms.veilcollector.model.PlayerSettings;
import com.pathrealms.veilcollector.paper.filter.MaterialFilters;

/**
 * Cancels dropped-item pickups for players whose filter disallows the item.
 */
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
        if (settings == null) {
            return;
        }

        String itemId = MaterialFilters.toItemId(event.getItem().getItemStack().getType());
        if (!settings.shouldPickup(itemId)) {
            event.setCancelled(true);
        }
    }
}
