// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.model;

import java.util.EnumSet;
import java.util.Set;

import org.bukkit.Material;

public final class PlayerSettings {
    private boolean enabled;
    private FilterMode mode = FilterMode.WHITELIST;
    private final Set<Material> materials = EnumSet.noneOf(Material.class);

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public FilterMode getMode() {
        return mode;
    }

    public void setMode(FilterMode mode) {
        this.mode = mode;
    }

    public Set<Material> getMaterials() {
        return materials;
    }
}
