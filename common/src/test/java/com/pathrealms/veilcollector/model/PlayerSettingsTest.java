// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class PlayerSettingsTest {
    @Test
    void disabledOrEmptyFilterAllowsAllPickups() {
        PlayerSettings settings = new PlayerSettings();
        assertTrue(settings.shouldPickup("cobblestone"));

        settings.setEnabled(true);
        assertTrue(settings.shouldPickup("cobblestone"));

        settings.addItem("diamond");
        settings.setEnabled(false);
        assertTrue(settings.shouldPickup("cobblestone"));
    }

    @Test
    void enforcesWhitelistAndBlacklistModes() {
        PlayerSettings settings = new PlayerSettings();
        settings.setEnabled(true);
        settings.addItem("minecraft:Diamond");
        settings.addItem("ancient-debris");

        settings.setMode(FilterMode.WHITELIST);
        assertTrue(settings.shouldPickup("diamond"));
        assertTrue(settings.shouldPickup("ancient_debris"));
        assertFalse(settings.shouldPickup("cobblestone"));

        settings.setMode(FilterMode.BLACKLIST);
        assertFalse(settings.shouldPickup("diamond"));
        assertTrue(settings.shouldPickup("cobblestone"));
    }

    @Test
    void snapshotReturnsSortedUnmodifiableIds() {
        PlayerSettings settings = new PlayerSettings();
        settings.addItems(List.of("stone", "diamond", "coal"));
        assertEquals(List.of("coal", "diamond", "stone"), settings.snapshotItemIds());
    }
}
