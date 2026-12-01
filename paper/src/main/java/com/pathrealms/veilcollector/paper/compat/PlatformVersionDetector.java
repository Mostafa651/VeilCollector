// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.paper.compat;

import org.bukkit.Bukkit;

/**
 * Detects the running Minecraft version on Paper forks (Paper, Purpur, Folia)
 * as well as Spigot and CraftBukkit servers.
 */
public final class PlatformVersionDetector {
    private PlatformVersionDetector() {
    }

    public static String detectMinecraftVersion() {
        try {
            return Bukkit.getMinecraftVersion();
        } catch (LinkageError | UnsupportedOperationException ignored) {
            return Bukkit.getBukkitVersion();
        }
    }
}
