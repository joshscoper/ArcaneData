package com.aleandarcana.survival.api.model;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/** One owned claim, plus sets of trusted and blocked claims. */
public final class LandClaims {
    private String owned; // may be null
    private final Set<String> trusted = new LinkedHashSet<>();
    private final Set<String> blocked = new LinkedHashSet<>();

    public String getOwned() { return owned; }
    public void setOwned(String owned) { this.owned = owned; }

    public Set<String> getTrusted() { return trusted; }
    public Set<String> getBlocked() { return blocked; }

    public boolean addTrusted(String id) { return trusted.add(Objects.requireNonNull(id)); }
    public boolean addBlocked(String id) { return blocked.add(Objects.requireNonNull(id)); }
    public boolean removeTrusted(String id) { return trusted.remove(id); }
    public boolean removeBlocked(String id) { return blocked.remove(id); }

    /** Utility: move a claim from trusted->blocked or vice versa safely. */
    public void move(String id, boolean toBlocked) {
        if (toBlocked) {
            trusted.remove(id);
            blocked.add(id);
        } else {
            blocked.remove(id);
            trusted.add(id);
        }
    }
}
