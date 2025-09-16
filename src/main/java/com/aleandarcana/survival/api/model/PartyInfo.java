package com.aleandarcana.survival.api.model;

import java.time.Instant;
import java.util.UUID;

public final class PartyInfo {
    public enum Role { LEADER, MODERATOR, MEMBER }

    private UUID partyId; // null if not in party
    private Role role;
    private Instant joinedAt;

    public UUID getPartyId() { return partyId; }
    public void setPartyId(UUID partyId) { this.partyId = partyId; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public Instant getJoinedAt() { return joinedAt; }
    public void setJoinedAt(Instant joinedAt) { this.joinedAt = joinedAt; }
}
