package com.aleandarcana.survival.api.model;

import java.net.InetAddress;
import java.time.Instant;
import java.util.*;

public final class PlayerProfile {
    private final UUID uuid;
    private String name;

    private Instant firstJoin;
    private Instant lastSeen;
    private InetAddress lastIp;

    private int schema = 6; // current schema

    private final EnumMap<Profession, ProfessionProgress> professions = new EnumMap<>(Profession.class);

    private final PlayerEconomy economy = new PlayerEconomy();
    private final BattlePassProgress battlePass = new BattlePassProgress();
    private final SocialData social = new SocialData();
    private final PlayerStats stats = new PlayerStats();
    private final ModerationLog moderation = new ModerationLog();
    private final PartyInfo party = new PartyInfo();
    private final LandClaims claims = new LandClaims();
    private final Titles titles = new Titles();
    private final Achievements achievements = new Achievements();
    private final PlayerMail mail = new PlayerMail();

    public PlayerProfile(UUID uuid, String name) {
        this.uuid = Objects.requireNonNull(uuid);
        this.name = Objects.requireNonNull(name);
        for (Profession p : Profession.values()) {
            professions.put(p, new ProfessionProgress(1, 0));
        }
    }

    public UUID getUuid() { return uuid; }

    public String getName() { return name; }
    public void setName(String name) { this.name = Objects.requireNonNull(name); }

    public Instant getFirstJoin() { return firstJoin; }
    public void setFirstJoin(Instant firstJoin) { this.firstJoin = firstJoin; }

    public Instant getLastSeen() { return lastSeen; }
    public void setLastSeen(Instant lastSeen) { this.lastSeen = lastSeen; }

    public InetAddress getLastIp() { return lastIp; }
    public void setLastIp(InetAddress lastIp) { this.lastIp = lastIp; }

    public int getSchema() { return schema; }
    public void setSchema(int schema) { this.schema = schema; }

    public EnumMap<Profession, ProfessionProgress> getProfessions() { return professions; }
    public PlayerEconomy getEconomy() { return economy; }
    public BattlePassProgress getBattlePass() { return battlePass; }
    public SocialData getSocial() { return social; }
    public PlayerStats getStats() { return stats; }
    public ModerationLog getModeration() { return moderation; }
    public PartyInfo getParty() { return party; }
    public LandClaims getClaims() { return claims; }
    public Titles getTitles() { return titles; }
    public Achievements getAchievements() { return achievements; }
    public PlayerMail getMail() { return mail; }
}
