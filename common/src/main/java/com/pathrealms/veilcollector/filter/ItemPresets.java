// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.filter;

import java.util.Locale;
import java.util.Set;

/**
 * Platform-independent item identifier normalization and built-in filter presets.
 */
public final class ItemPresets {
    private static final Set<String> ORES = Set.of(
            "coal", "coal_ore", "deepslate_coal_ore",
            "raw_iron", "iron_ore", "deepslate_iron_ore",
            "iron_ingot",
            "raw_copper", "copper_ingot", "copper_ore", "deepslate_copper_ore",
            "raw_gold", "gold_ingot", "gold_ore", "deepslate_gold_ore",
            "gold_nugget", "nether_gold_ore",
            "redstone", "redstone_ore", "deepslate_redstone_ore",
            "lapis_lazuli", "lapis_ore", "deepslate_lapis_ore",
            "diamond", "diamond_ore", "deepslate_diamond_ore",
            "emerald", "emerald_ore", "deepslate_emerald_ore",
            "quartz", "nether_quartz_ore", "ancient_debris");

    private static final Set<String> STONES = Set.of(
            "stone", "cobblestone",
            "deepslate", "cobbled_deepslate",
            "andesite", "granite", "diorite");

    private ItemPresets() {
    }

    /**
     * Returns the canonical Minecraft item IDs for a built-in preset, or {@code null} if unknown.
     */
    public static Set<String> preset(String name) {
        if (name == null) {
            return null;
        }
        return switch (name.trim().toLowerCase(Locale.ROOT)) {
            case "ore", "ores" -> ORES;
            case "stones" -> STONES;
            default -> null;
        };
    }

    /**
     * Normalizes user or config input (spaces, hyphens, optional {@code minecraft:} prefix)
     * into a lowercase canonical item path, or {@code null} when empty.
     */
    public static String normalizeItemId(String raw) {
        if (raw == null) {
            return null;
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        if (normalized.startsWith("minecraft:")) {
            normalized = normalized.substring("minecraft:".length());
        }
        normalized = normalized.replace(' ', '_').replace('-', '_');
        return normalized.isEmpty() ? null : normalized;
    }
}
