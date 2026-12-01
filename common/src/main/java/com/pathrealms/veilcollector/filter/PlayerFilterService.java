// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.filter;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.pathrealms.veilcollector.model.FilterMode;
import com.pathrealms.veilcollector.model.PlayerSettings;

/**
 * Thread-safe filter registry shared across Paper, Purpur, Folia, NeoForge, and Forge adapters.
 */
public final class PlayerFilterService {
    private final Map<UUID, PlayerSettings> playerSettings = new ConcurrentHashMap<>();

    public Map<UUID, PlayerSettings> asMap() {
        return Collections.unmodifiableMap(playerSettings);
    }

    public void loadAll(Map<UUID, PlayerSettings> loaded) {
        playerSettings.putAll(loaded);
    }

    public PlayerSettings getIfPresent(UUID playerId) {
        return playerSettings.get(playerId);
    }

    public PlayerSettings settingsFor(UUID playerId) {
        return playerSettings.computeIfAbsent(playerId, ignored -> new PlayerSettings());
    }

    public boolean shouldPickup(UUID playerId, String itemId) {
        PlayerSettings settings = playerSettings.get(playerId);
        return settings == null || settings.shouldPickup(itemId);
    }

    public int addItems(UUID playerId, Collection<String> itemIds) {
        return settingsFor(playerId).addItems(itemIds).size();
    }

    public int removeItems(UUID playerId, Collection<String> itemIds) {
        return settingsFor(playerId).removeItems(itemIds).size();
    }

    public void clearItems(UUID playerId) {
        settingsFor(playerId).clearItems();
    }

    public void setEnabled(UUID playerId, boolean enabled) {
        settingsFor(playerId).setEnabled(enabled);
    }

    public void setMode(UUID playerId, FilterMode mode) {
        settingsFor(playerId).setMode(mode);
    }

    public Set<String> resolveTargetIds(String rawInput) {
        Set<String> preset = ItemPresets.preset(rawInput);
        if (preset != null) {
            return preset;
        }
        String normalized = ItemPresets.normalizeItemId(rawInput);
        return normalized != null ? Set.of(normalized) : Set.of();
    }
}
