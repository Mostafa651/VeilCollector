// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.neoforge;

import java.util.UUID;

import com.pathrealms.veilcollector.VeilCollectorConstants;
import com.pathrealms.veilcollector.compat.ServerCompatibility;
import com.pathrealms.veilcollector.filter.PlayerFilterService;

/**
 * NeoForge loader entrypoint wired to the shared {@code :common} filter service.
 * Bind {@code @Mod(VeilCollectorConstants.MOD_ID)}, pickup events, and Brigadier commands
 * when compiling against the NeoForge ModDevGradle dependency.
 */
public final class VeilCollectorNeoForge {
    private final PlayerFilterService filterService = new PlayerFilterService();

    public String modId() {
        return VeilCollectorConstants.MOD_ID;
    }

    public ServerCompatibility.ServerFamily platform() {
        return ServerCompatibility.ServerFamily.NEOFORGE;
    }

    public PlayerFilterService filterService() {
        return filterService;
    }

    public boolean allowPickup(UUID playerId, String itemId) {
        return filterService.shouldPickup(playerId, itemId);
    }
}
