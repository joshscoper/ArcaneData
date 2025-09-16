package com.aleandarcana.survival.api.model;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

/** Friends & ignored lists as UUID sets for compatibility across plugins. */
public final class SocialData {
    private final Set<UUID> friends = new LinkedHashSet<>();
    private final Set<UUID> ignored = new LinkedHashSet<>();

    public Set<UUID> getFriends() { return friends; }
    public Set<UUID> getIgnored() { return ignored; }
}
