// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.paper.filter;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

import org.bukkit.Material;

import com.pathrealms.veilcollector.filter.ItemPresets;

/**
 * Resolves {@link ItemPresets} identifiers and user input into valid Bukkit {@link Material} items.
 */
public final class MaterialFilters {
    private MaterialFilters() {
    }

    public static Set<Material> preset(String name) {
        Set<String> presetIds = ItemPresets.preset(name);
        if (presetIds == null) {
            return null;
        }
        Set<Material> materials = EnumSet.noneOf(Material.class);
        for (String itemId : presetIds) {
            Material material = Material.matchMaterial(itemId);
            if (isFilterableItem(material)) {
                materials.add(material);
            }
        }
        return Collections.unmodifiableSet(materials);
    }

    public static Material parseItem(String name) {
        String normalized = ItemPresets.normalizeItemId(name);
        if (normalized == null) {
            return null;
        }
        Material material = Material.matchMaterial(normalized);
        return isFilterableItem(material) ? material : null;
    }

    public static String toItemId(Material material) {
        return material.name().toLowerCase(Locale.ROOT);
    }

    public static boolean isFilterableItem(Material material) {
        return material != null && material.isItem() && !material.isAir();
    }
}
