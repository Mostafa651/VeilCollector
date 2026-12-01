// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.paper.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.bukkit.Material;
import org.junit.jupiter.api.Test;

class MaterialFiltersTest {
    @Test
    void rejectsNullOrBlankInputsWithoutServerRegistry() {
        assertNull(MaterialFilters.parseItem(null));
        assertNull(MaterialFilters.parseItem("   "));
        assertNull(MaterialFilters.parseItem("minecraft:"));
        assertNull(MaterialFilters.preset("other"));
        assertFalse(MaterialFilters.isFilterableItem(null));
    }

    @Test
    void convertsMaterialEnumToLowercaseItemId() {
        assertEquals("ancient_debris", MaterialFilters.toItemId(Material.ANCIENT_DEBRIS));
        assertEquals("diamond", MaterialFilters.toItemId(Material.DIAMOND));
    }
}
