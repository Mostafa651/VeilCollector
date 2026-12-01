// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.pathrealms.veilcollector.model.FilterMode;

class PlayerFilterServiceTest {
    @Test
    void tracksPerPlayerFiltersIndependently() {
        PlayerFilterService service = new PlayerFilterService();
        UUID alice = UUID.randomUUID();
        UUID bob = UUID.randomUUID();

        service.setEnabled(alice, true);
        service.setMode(alice, FilterMode.WHITELIST);
        service.addItems(alice, Set.of("diamond"));

        assertTrue(service.shouldPickup(alice, "diamond"));
        assertFalse(service.shouldPickup(alice, "stone"));
        assertTrue(service.shouldPickup(bob, "stone"));
    }

    @Test
    void resolvesPresetsAndIndividualItems() {
        PlayerFilterService service = new PlayerFilterService();
        assertTrue(service.resolveTargetIds("ores").contains("ancient_debris"));
        assertEquals(Set.of("ender_pearl"), service.resolveTargetIds("minecraft:Ender-Pearl"));
    }
}
