package com.aleandarcana.survival.api.model;

import java.util.LinkedHashSet;
import java.util.Set;

/** Minimal cross-plugin Battle Pass state. */
public final class BattlePassProgress {
    private String seasonId;
    private int tier;
    private long xp;
    private boolean isPremium;
    private final Set<String> claimedRewards = new LinkedHashSet<>();

    public String getSeasonId() { return seasonId; }
    public void setSeasonId(String seasonId) { this.seasonId = seasonId; }

    public int getTier() { return tier; }
    public void setTier(int tier) { this.tier = tier; }

    public long getXp() { return xp; }
    public void setXp(long xp) { this.xp = xp; }

    public boolean isPremium() { return isPremium; }
    public void setPremium(boolean premium) { isPremium = premium; }

    public Set<String> getClaimedRewards() { return claimedRewards; }
}
