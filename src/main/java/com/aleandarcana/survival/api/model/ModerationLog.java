package com.aleandarcana.survival.api.model;

/** Aggregate counters + live flags for moderation state. */
public final class ModerationLog {
    private long mutes;
    private long warns;
    private long kicks;
    private long bans;

    private boolean isMuted;
    private boolean isFrozen;
    private boolean isBanned;

    public long getMutes() { return mutes; }
    public void setMutes(long mutes) { this.mutes = mutes; }
    public void incMutes(long d) { this.mutes += d; }

    public long getWarns() { return warns; }
    public void setWarns(long warns) { this.warns = warns; }
    public void incWarns(long d) { this.warns += d; }

    public long getKicks() { return kicks; }
    public void setKicks(long kicks) { this.kicks = kicks; }
    public void incKicks(long d) { this.kicks += d; }

    public long getBans() { return bans; }
    public void setBans(long bans) { this.bans = bans; }
    public void incBans(long d) { this.bans += d; }

    public boolean isMuted() { return isMuted; }
    public void setMuted(boolean muted) { isMuted = muted; }

    public boolean isFrozen() { return isFrozen; }
    public void setFrozen(boolean frozen) { isFrozen = frozen; }

    public boolean isBanned() { return isBanned; }
    public void setBanned(boolean banned) { isBanned = banned; }
}
