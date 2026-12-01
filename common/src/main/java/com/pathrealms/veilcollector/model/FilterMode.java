// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.model;

import java.util.Locale;

/**
 * Determines whether a player's item filter acts as an allow-list or deny-list.
 */
public enum FilterMode {
    WHITELIST,
    BLACKLIST;

    /**
     * Lowercase identifier used in commands and storage files.
     */
    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /**
     * Parses a mode name case-insensitively, returning {@code null} if unrecognized.
     */
    public static FilterMode parse(String value) {
        if (value == null) {
            return null;
        }
        return switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "whitelist" -> WHITELIST;
            case "blacklist" -> BLACKLIST;
            default -> null;
        };
    }

    /**
     * Parses a mode name case-insensitively, falling back to {@code fallback} if unrecognized.
     */
    public static FilterMode fromString(String value, FilterMode fallback) {
        FilterMode parsed = parse(value);
        return parsed != null ? parsed : fallback;
    }
}
