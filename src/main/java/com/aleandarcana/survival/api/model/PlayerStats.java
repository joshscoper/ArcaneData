package com.aleandarcana.survival.api.model;

public final class PlayerStats {
    private long kills;
    private long deaths;

    public long getKills() { return kills; }
    public void setKills(long kills) { this.kills = kills; }
    public void incKills(long d) { this.kills += d; }

    public long getDeaths() { return deaths; }
    public void setDeaths(long deaths) { this.deaths = deaths; }
    public void incDeaths(long d) { this.deaths += d; }
}
