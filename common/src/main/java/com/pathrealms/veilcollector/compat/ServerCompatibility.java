// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.compat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure-Java Minecraft version range and server/loader family detection.
 */
public final class ServerCompatibility {
    private static final Pattern VERSION_PATTERN = Pattern.compile("^(\\d+(?:\\.\\d+)*)");

    private ServerCompatibility() {
    }

    public static VersionStatus checkVersion(String version, String minimum, String maximumTested) {
        List<Integer> parsedVersion = parseVersion(version);
        List<Integer> parsedMinimum = parseVersion(minimum);
        List<Integer> parsedMaximum = parseVersion(maximumTested);
        if (parsedVersion == null || parsedMinimum == null || parsedMaximum == null) {
            return VersionStatus.UNKNOWN;
        }
        if (compare(parsedVersion, parsedMinimum) < 0) {
            return VersionStatus.TOO_OLD;
        }
        if (compare(parsedVersion, parsedMaximum) > 0) {
            return VersionStatus.NEWER_THAN_TESTED;
        }
        return VersionStatus.SUPPORTED;
    }

    public static ServerFamily serverFamily(String serverName) {
        if (serverName == null) {
            return ServerFamily.UNVERIFIED;
        }
        String normalized = serverName.toLowerCase(Locale.ROOT);
        if (normalized.contains("folia")) {
            return ServerFamily.FOLIA;
        }
        if (normalized.contains("purpur")) {
            return ServerFamily.PURPUR;
        }
        if (normalized.contains("paper")) {
            return ServerFamily.PAPER;
        }
        if (normalized.contains("spigot")) {
            return ServerFamily.SPIGOT;
        }
        if (normalized.contains("craftbukkit") || normalized.contains("bukkit")) {
            return ServerFamily.BUKKIT;
        }
        if (normalized.contains("neoforge")) {
            return ServerFamily.NEOFORGE;
        }
        if (normalized.contains("forge")) {
            return ServerFamily.FORGE;
        }
        return ServerFamily.UNVERIFIED;
    }

    private static List<Integer> parseVersion(String version) {
        if (version == null) {
            return null;
        }
        Matcher matcher = VERSION_PATTERN.matcher(version.trim());
        if (!matcher.find()) {
            return null;
        }

        List<Integer> components = new ArrayList<>();
        for (String component : matcher.group(1).split("\\.")) {
            try {
                components.add(Integer.parseInt(component));
            } catch (NumberFormatException exception) {
                return null;
            }
        }
        return components;
    }

    private static int compare(List<Integer> first, List<Integer> second) {
        int length = Math.max(first.size(), second.size());
        for (int index = 0; index < length; index++) {
            int firstComponent = index < first.size() ? first.get(index) : 0;
            int secondComponent = index < second.size() ? second.get(index) : 0;
            if (firstComponent != secondComponent) {
                return Integer.compare(firstComponent, secondComponent);
            }
        }
        return 0;
    }

    public enum VersionStatus {
        SUPPORTED,
        TOO_OLD,
        NEWER_THAN_TESTED,
        UNKNOWN
    }

    public enum ServerFamily {
        PAPER("Paper"),
        PURPUR("Purpur"),
        FOLIA("Folia"),
        SPIGOT("Spigot"),
        BUKKIT("Bukkit"),
        NEOFORGE("NeoForge"),
        FORGE("Forge"),
        UNVERIFIED("unverified");

        private final String displayName;

        ServerFamily(String displayName) {
            this.displayName = displayName;
        }

        public String displayName() {
            return displayName;
        }
    }
}
