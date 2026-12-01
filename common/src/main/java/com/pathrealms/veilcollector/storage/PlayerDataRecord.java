// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.storage;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.pathrealms.veilcollector.model.FilterMode;
import com.pathrealms.veilcollector.model.PlayerSettings;

/**
 * Immutable snapshot of one player's persisted filter state.
 */
public record PlayerDataRecord(
        UUID playerId,
        String playerName,
        boolean enabled,
        FilterMode mode,
        List<String> items) {

    public PlayerDataRecord {
        Objects.requireNonNull(playerId, "playerId");
        Objects.requireNonNull(mode, "mode");
        items = List.copyOf(items);
    }

    public static PlayerDataRecord fromSettings(UUID playerId, String playerName, PlayerSettings settings) {
        return new PlayerDataRecord(
                playerId,
                playerName,
                settings.isEnabled(),
                settings.getMode(),
                settings.snapshotItemIds());
    }
}
