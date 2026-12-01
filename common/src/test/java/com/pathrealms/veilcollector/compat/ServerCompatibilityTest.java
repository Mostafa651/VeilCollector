// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.pathrealms.veilcollector.VeilCollectorConstants;

class ServerCompatibilityTest {
    @Test
    void acceptsMinimumAndIntermediateVersions() {
        assertEquals(ServerCompatibility.VersionStatus.SUPPORTED,
                ServerCompatibility.checkVersion(
                        VeilCollectorConstants.MINIMUM_VERSION,
                        VeilCollectorConstants.MINIMUM_VERSION,
                        VeilCollectorConstants.MAXIMUM_TESTED_VERSION));
        assertEquals(ServerCompatibility.VersionStatus.SUPPORTED,
                ServerCompatibility.checkVersion(
                        "26.1.2-R0.1-SNAPSHOT",
                        VeilCollectorConstants.MINIMUM_VERSION,
                        VeilCollectorConstants.MAXIMUM_TESTED_VERSION));
        assertEquals(ServerCompatibility.VersionStatus.SUPPORTED,
                ServerCompatibility.checkVersion(
                        "26.2",
                        VeilCollectorConstants.MINIMUM_VERSION,
                        VeilCollectorConstants.MAXIMUM_TESTED_VERSION));
        assertEquals(ServerCompatibility.VersionStatus.SUPPORTED,
                ServerCompatibility.checkVersion(
                        VeilCollectorConstants.MAXIMUM_TESTED_VERSION,
                        VeilCollectorConstants.MINIMUM_VERSION,
                        VeilCollectorConstants.MAXIMUM_TESTED_VERSION));
    }

    @Test
    void distinguishesVersionsOutsideSupportedRange() {
        assertEquals(ServerCompatibility.VersionStatus.TOO_OLD,
                ServerCompatibility.checkVersion(
                        "1.21.10",
                        VeilCollectorConstants.MINIMUM_VERSION,
                        VeilCollectorConstants.MAXIMUM_TESTED_VERSION));
        assertEquals(ServerCompatibility.VersionStatus.NEWER_THAN_TESTED,
                ServerCompatibility.checkVersion(
                        "26.4",
                        VeilCollectorConstants.MINIMUM_VERSION,
                        VeilCollectorConstants.MAXIMUM_TESTED_VERSION));
        assertEquals(ServerCompatibility.VersionStatus.UNKNOWN,
                ServerCompatibility.checkVersion(
                        "unknown",
                        VeilCollectorConstants.MINIMUM_VERSION,
                        VeilCollectorConstants.MAXIMUM_TESTED_VERSION));
    }

    @Test
    void identifiesSupportedPlatformsByServerName() {
        assertEquals(ServerCompatibility.ServerFamily.PAPER, ServerCompatibility.serverFamily("Paper"));
        assertEquals(ServerCompatibility.ServerFamily.PURPUR, ServerCompatibility.serverFamily("Purpur"));
        assertEquals(ServerCompatibility.ServerFamily.FOLIA, ServerCompatibility.serverFamily("Folia"));
        assertEquals(ServerCompatibility.ServerFamily.SPIGOT, ServerCompatibility.serverFamily("Spigot"));
        assertEquals(ServerCompatibility.ServerFamily.BUKKIT, ServerCompatibility.serverFamily("CraftBukkit"));
        assertEquals(ServerCompatibility.ServerFamily.NEOFORGE, ServerCompatibility.serverFamily("NeoForge"));
        assertEquals(ServerCompatibility.ServerFamily.FORGE, ServerCompatibility.serverFamily("Forge"));
        assertEquals(ServerCompatibility.ServerFamily.UNVERIFIED, ServerCompatibility.serverFamily("CustomServer"));
    }
}
