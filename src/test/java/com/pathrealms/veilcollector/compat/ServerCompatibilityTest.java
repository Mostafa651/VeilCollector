// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ServerCompatibilityTest {
    @Test
    void acceptsSupportedVersionRangeIncludingPatchVersions() {
        assertEquals(ServerCompatibility.VersionStatus.SUPPORTED,
                ServerCompatibility.checkVersion("1.21.11", "1.21.11", "26.3"));
        assertEquals(ServerCompatibility.VersionStatus.SUPPORTED,
                ServerCompatibility.checkVersion("26.1.1", "1.21.11", "26.3"));
        assertEquals(ServerCompatibility.VersionStatus.SUPPORTED,
                ServerCompatibility.checkVersion("26.3", "1.21.11", "26.3"));
    }

    @Test
    void identifiesOlderNewerAndUnknownVersions() {
        assertEquals(ServerCompatibility.VersionStatus.TOO_OLD,
                ServerCompatibility.checkVersion("1.21.10", "1.21.11", "26.3"));
        assertEquals(ServerCompatibility.VersionStatus.NEWER_THAN_TESTED,
                ServerCompatibility.checkVersion("26.4", "1.21.11", "26.3"));
        assertEquals(ServerCompatibility.VersionStatus.UNKNOWN,
                ServerCompatibility.checkVersion("unknown", "1.21.11", "26.3"));
    }

    @Test
    void identifiesPaperFamilyImplementations() {
        assertEquals(ServerCompatibility.ServerFamily.PAPER, ServerCompatibility.serverFamily("Paper"));
        assertEquals(ServerCompatibility.ServerFamily.PURPUR, ServerCompatibility.serverFamily("Purpur"));
        assertEquals(ServerCompatibility.ServerFamily.FOLIA, ServerCompatibility.serverFamily("Folia"));
        assertEquals(ServerCompatibility.ServerFamily.UNVERIFIED, ServerCompatibility.serverFamily("Spigot"));
    }
}
