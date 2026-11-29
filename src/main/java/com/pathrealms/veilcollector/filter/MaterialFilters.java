// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.filter;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

import org.bukkit.Material;

public final class MaterialFilters {
    private static final Set<Material> ORES = Collections.unmodifiableSet(EnumSet.of(
            Material.COAL, Material.COAL_ORE, Material.DEEPSLATE_COAL_ORE,
            Material.RAW_IRON, Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE,
            Material.IRON_INGOT,
            Material.RAW_COPPER, Material.COPPER_INGOT, Material.COPPER_ORE, Material.DEEPSLATE_COPPER_ORE,
            Material.RAW_GOLD, Material.GOLD_INGOT, Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE,
            Material.GOLD_NUGGET, Material.NETHER_GOLD_ORE,
            Material.REDSTONE, Material.REDSTONE_ORE, Material.DEEPSLATE_REDSTONE_ORE,
            Material.LAPIS_LAZULI, Material.LAPIS_ORE, Material.DEEPSLATE_LAPIS_ORE,
            Material.DIAMOND, Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE,
            Material.EMERALD, Material.EMERALD_ORE, Material.DEEPSLATE_EMERALD_ORE,
            Material.QUARTZ, Material.NETHER_QUARTZ_ORE, Material.ANCIENT_DEBRIS));
    private static final Set<Material> STONES = Collections.unmodifiableSet(EnumSet.of(
            Material.STONE, Material.COBBLESTONE,
            Material.DEEPSLATE, Material.COBBLED_DEEPSLATE,
            Material.ANDESITE, Material.GRANITE, Material.DIORITE));

    private MaterialFilters() {
    }

    public static Set<Material> preset(String name) {
        return switch (name.toLowerCase(Locale.ROOT)) {
            case "ore", "ores" -> ORES;
            case "stones" -> STONES;
            default -> null;
        };
    }

    public static Material parseItem(String name) {
        String normalized = name.trim().toLowerCase(Locale.ROOT).replace("minecraft:", "")
                .replace(' ', '_').replace('-', '_');
        Material material = Material.matchMaterial(normalized);
        return material != null && material.isItem() && !material.isAir() ? material : null;
    }
}
