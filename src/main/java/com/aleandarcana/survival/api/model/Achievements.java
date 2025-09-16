package com.aleandarcana.survival.api.model;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/** Simple string IDs for custom achievements. */
public final class Achievements {
    private final Set<String> earned = new LinkedHashSet<>();

    public Set<String> getEarned() { return earned; }

    public boolean add(String id) { return earned.add(Objects.requireNonNull(id)); }
    public boolean remove(String id) { return earned.remove(Objects.requireNonNull(id)); }
    public boolean has(String id) { return earned.contains(id); }
}
