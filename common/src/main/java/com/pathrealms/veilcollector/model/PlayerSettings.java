// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.pathrealms.veilcollector.filter.ItemPresets;

public final class PlayerSettings {
    private volatile boolean enabled;
    private volatile FilterMode mode = FilterMode.WHITELIST;
    private final Set<String> itemIds = ConcurrentHashMap.newKeySet();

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
        this.mode = Objects.requireNonNull(mode, "mode");
    }

    public Set<String> getItemIds() {
        return Collections.unmodifiableSet(itemIds);
    }

    public List<String> snapshotItemIds() {
        List<String> snapshot = new ArrayList<>(itemIds);
        Collections.sort(snapshot);
        return Collections.unmodifiableList(snapshot);
    }

    public boolean addItem(String itemId) {
        String normalized = ItemPresets.normalizeItemId(itemId);
        return normalized != null && itemIds.add(normalized);
    }

    public Set<String> addItems(Collection<String> additions) {
        Set<String> added = ConcurrentHashMap.newKeySet();
        for (String itemId : additions) {
            String normalized = ItemPresets.normalizeItemId(itemId);
            if (normalized != null && itemIds.add(normalized)) {
                added.add(normalized);
            }
        }
        return added;
    }

    public boolean removeItem(String itemId) {
        String normalized = ItemPresets.normalizeItemId(itemId);
        return normalized != null && itemIds.remove(normalized);
    }

    public Set<String> removeItems(Collection<String> removals) {
        Set<String> removed = ConcurrentHashMap.newKeySet();
        for (String itemId : removals) {
            String normalized = ItemPresets.normalizeItemId(itemId);
            if (normalized != null && itemIds.remove(normalized)) {
                removed.add(normalized);
            }
        }
        return removed;
    }

    public void clearItems() {
        itemIds.clear();
    }

    public boolean shouldPickup(String itemId) {
        if (!enabled || itemIds.isEmpty()) {
            return true;
        }
        String normalized = ItemPresets.normalizeItemId(itemId);
        boolean listed = normalized != null && itemIds.contains(normalized);
        return mode == FilterMode.WHITELIST ? listed : !listed;
    }
}
