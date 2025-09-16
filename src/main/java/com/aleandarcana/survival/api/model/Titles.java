package com.aleandarcana.survival.api.model;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/** String IDs for cosmetic/player titles, with an active selection. */
public final class Titles {
    private final Set<String> owned = new LinkedHashSet<>();
    private String active; // may be null

    public Set<String> getOwned() { return owned; }

    public String getActive() { return active; }
    public void setActive(String active) {
        if (active != null && !owned.contains(active)) {
            throw new IllegalArgumentException("Active title must be owned");
        }
        this.active = active;
    }

    public boolean addOwned(String titleId) { return owned.add(Objects.requireNonNull(titleId)); }

    public boolean removeOwned(String titleId) {
        boolean removed = owned.remove(titleId);
        if (removed && Objects.equals(active, titleId)) active = null;
        return removed;
    }

    public boolean has(String titleId) { return owned.contains(titleId); }
}
