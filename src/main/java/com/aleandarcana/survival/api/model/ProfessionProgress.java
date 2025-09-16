package com.aleandarcana.survival.api.model;

/** Level + XP pair; XP curve is defined by game logic outside the model. */
public final class ProfessionProgress {
    private int level;
    private long xp;

    public ProfessionProgress() {}
    public ProfessionProgress(int level, long xp) { this.level = level; this.xp = xp; }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }

    public long getXp() { return xp; }
    public void setXp(long xp) { this.xp = xp; }
}
