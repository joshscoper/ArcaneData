package com.aleandarcana.survival.core;

import com.aleandarcana.survival.api.model.*;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.Plugin;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public final class PlayerDataService {
    private final Plugin plugin;
    private final YamlStorage storage;
    private final Scheduler scheduler;

    private final Map<UUID, PlayerProfile> cache = new ConcurrentHashMap<>();
    private final long autosaveTicks;

    public PlayerDataService(Plugin plugin, YamlStorage storage, Scheduler scheduler) {
        this.plugin = plugin;
        this.storage = storage;
        this.scheduler = scheduler;
        this.autosaveTicks = TimeUnit.MINUTES.toSeconds(5) * 20L; // 5 minutes
    }

    // ---------- Lifecycle ----------
    public void startAutosaveTask() {
        scheduler.runRepeatingSync(autosaveTicks, autosaveTicks, this::flushAllSafe);
    }

    public void flushAllSafe() {
        for (var uuid : cache.keySet()) {
            try { storage.save(cache.get(uuid)); } catch (Exception e) {
                plugin.getSLF4JLogger().error("Autosave failed for {}", uuid, e);
            }
        }
    }

    public void flushAndShutdown() {
        flushAllSafe();
    }

    // ---------- Loading / Creating ----------
    public Optional<PlayerProfile> get(UUID uuid) {
        var existing = cache.get(uuid);
        if (existing != null) return Optional.of(existing);

        return storage.load(uuid).map(p -> {
            cache.put(uuid, p);
            return p;
        });
    }

    public PlayerProfile getOrCreate(OfflinePlayer player) {
        return get(player.getUniqueId()).orElseGet(() -> {
            var p = new PlayerProfile(player.getUniqueId(), player.getName() == null ? "Unknown" : player.getName());
            p.setFirstJoin(Instant.now());
            cache.put(player.getUniqueId(), p);
            return p;
        });
    }

    // ---------- Save ----------
    public void save(UUID uuid) {
        var p = cache.get(uuid);
        if (p == null) return;
        scheduler.runAsync(() -> {
            try { storage.save(p); } catch (Exception e) {
                plugin.getSLF4JLogger().error("Failed to save {}", uuid, e);
            }
        });
    }

    // ---------- Query/Update Facade (examples) ----------
    // You can grow this section as you wire in other plugins.

    // Professions
    public ProfessionProgress getProfession(UUID uuid, Profession prof) {
        return get(uuid).map(pp -> pp.getProfessions().get(prof)).orElse(null);
    }
    public void setProfession(UUID uuid, Profession prof, int level, long xp) {
        get(uuid).ifPresent(pp -> {
            var pr = pp.getProfessions().get(prof);
            if (pr == null) { pr = new ProfessionProgress(1,0); pp.getProfessions().put(prof, pr); }
            pr.setLevel(level); pr.setXp(xp);
            save(uuid);
        });
    }

    // Economy
    public long getBalance(UUID uuid) { return get(uuid).map(p -> p.getEconomy().getBalance()).orElse(0L); }
    public void setBalance(UUID uuid, long amount) { get(uuid).ifPresent(p -> { p.getEconomy().setBalance(amount); save(uuid); }); }

    // BattlePass
    public BattlePassProgress battlePass(UUID uuid) { return get(uuid).map(PlayerProfile::getBattlePass).orElse(null); }

    // Social
    public SocialData social(UUID uuid) { return get(uuid).map(PlayerProfile::getSocial).orElse(null); }

    // Stats
    public PlayerStats stats(UUID uuid) { return get(uuid).map(PlayerProfile::getStats).orElse(null); }

    // Moderation
    public ModerationLog moderation(UUID uuid) { return get(uuid).map(PlayerProfile::getModeration).orElse(null); }

    // Party
    public PartyInfo party(UUID uuid) { return get(uuid).map(PlayerProfile::getParty).orElse(null); }

    // Claims
    public LandClaims claims(UUID uuid) { return get(uuid).map(PlayerProfile::getClaims).orElse(null); }

    // Titles
    public Titles titles(UUID uuid) { return get(uuid).map(PlayerProfile::getTitles).orElse(null); }

    // Achievements
    public Achievements achievements(UUID uuid) { return get(uuid).map(PlayerProfile::getAchievements).orElse(null); }

    // Mail
    public PlayerMail mail(UUID uuid) { return get(uuid).map(PlayerProfile::getMail).orElse(null); }

    // Convenience: mark login/logout times
    public void markSeen(UUID uuid) {
        get(uuid).ifPresent(p -> { p.setLastSeen(Instant.now()); save(uuid); });
    }
}
