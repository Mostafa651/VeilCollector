// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.model;

import java.util.Locale;

public enum FilterMode {
    WHITELIST,
    BLACKLIST;

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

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

    public static FilterMode fromString(String value, FilterMode fallback) {
        FilterMode parsed = parse(value);
        return parsed != null ? parsed : fallback;
    }
}
