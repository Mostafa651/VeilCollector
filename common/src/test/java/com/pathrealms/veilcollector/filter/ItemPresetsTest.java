// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ItemPresetsTest {
    @Test
    void normalizesItemNamesConsistently() {
        assertEquals("ancient_debris", ItemPresets.normalizeItemId("minecraft:Ancient-Debris"));
        assertEquals("iron_ingot", ItemPresets.normalizeItemId("  Iron Ingot  "));
        assertNull(ItemPresets.normalizeItemId("   "));
        assertNull(ItemPresets.normalizeItemId(null));
    }

    @Test
    void resolvesBuiltInPresets() {
        assertNotNull(ItemPresets.preset("ore"));
        assertEquals(ItemPresets.preset("ore"), ItemPresets.preset("ORES"));
        assertTrue(ItemPresets.preset("ores").contains("ancient_debris"));
        assertTrue(ItemPresets.preset("stones").contains("cobbled_deepslate"));
        assertNull(ItemPresets.preset("unknown"));
    }
}
