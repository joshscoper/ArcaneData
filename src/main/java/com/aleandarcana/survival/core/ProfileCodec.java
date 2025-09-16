package com.aleandarcana.survival.core;

import com.aleandarcana.survival.api.model.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.net.InetAddress;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

final class ProfileCodec {
    private static final int CURRENT_SCHEMA = 6;

    static PlayerProfile decode(UUID uuid, YamlConfiguration yaml) {
        String name = yaml.getString("name", "Unknown");
        PlayerProfile p = new PlayerProfile(uuid, name);
        int schema = yaml.getInt("schema", 0);
        p.setSchema(schema);

        if (schema < CURRENT_SCHEMA) {
            migrateInPlace(yaml, schema);
            p.setSchema(CURRENT_SCHEMA);
        }

        if (yaml.contains("firstJoin")) p.setFirstJoin(parseInstant(yaml.getString("firstJoin")));
        if (yaml.contains("lastSeen"))  p.setLastSeen(parseInstant(yaml.getString("lastSeen")));
        if (yaml.contains("lastIp")) { try { p.setLastIp(InetAddress.getByName(yaml.getString("lastIp"))); } catch (Exception ignored) {} }

        // professions
        ConfigurationSection profSec = yaml.getConfigurationSection("professions");
        if (profSec != null) {
            for (String key : profSec.getKeys(false)) {
                try {
                    Profession prof = Profession.valueOf(key);
                    ConfigurationSection s = profSec.getConfigurationSection(key);
                    var progress = new ProfessionProgress(
                            s.getInt("level", 1),
                            s.getLong("xp", 0L)
                    );
                    p.getProfessions().put(prof, progress);
                } catch (IllegalArgumentException ignored) {}
            }
        }

        // economy
        if (yaml.isConfigurationSection("economy")) {
            var e = yaml.getConfigurationSection("economy");
            p.getEconomy().setBalance(e.getLong("balance", 0L));
        }

        // battle pass
        if (yaml.isConfigurationSection("battlePass")) {
            var bp = yaml.getConfigurationSection("battlePass");
            p.getBattlePass().setSeasonId(bp.getString("seasonId", null));
            p.getBattlePass().setTier(bp.getInt("tier", 0));
            p.getBattlePass().setXp(bp.getLong("xp", 0L));
            p.getBattlePass().setPremium(bp.getBoolean("isPremium", false));
            for (Object o : bp.getList("claimedRewards", List.of())) {
                if (o instanceof String s) p.getBattlePass().getClaimedRewards().add(s);
            }
        }

        // social
        if (yaml.isConfigurationSection("social")) {
            var s = yaml.getConfigurationSection("social");
            for (Object o : s.getList("friends", List.of())) {
                if (o instanceof String su) try { p.getSocial().getFriends().add(UUID.fromString(su)); } catch (Exception ignored) {}
            }
            for (Object o : s.getList("ignored", List.of())) {
                if (o instanceof String su) try { p.getSocial().getIgnored().add(UUID.fromString(su)); } catch (Exception ignored) {}
            }
        }

        // stats
        if (yaml.isConfigurationSection("stats")) {
            var st = yaml.getConfigurationSection("stats");
            p.getStats().setKills(st.getLong("kills", 0));
            p.getStats().setDeaths(st.getLong("deaths", 0));
        }

        // moderation (+ flags)
        if (yaml.isConfigurationSection("moderation")) {
            var m = yaml.getConfigurationSection("moderation");
            p.getModeration().setMutes(m.getLong("mutes", 0));
            p.getModeration().setWarns(m.getLong("warns", 0));
            p.getModeration().setKicks(m.getLong("kicks", 0));
            p.getModeration().setBans(m.getLong("bans", 0));
            p.getModeration().setMuted(m.getBoolean("isMuted", false));
            p.getModeration().setFrozen(m.getBoolean("isFrozen", false));
            p.getModeration().setBanned(m.getBoolean("isBanned", false));
        }

        // party
        if (yaml.isConfigurationSection("party")) {
            var pr = yaml.getConfigurationSection("party");
            String pid = pr.getString("partyId", null);
            if (pid != null) try { p.getParty().setPartyId(UUID.fromString(pid)); } catch (Exception ignored) {}
            String role = pr.getString("role", null);
            if (role != null) try { p.getParty().setRole(PartyInfo.Role.valueOf(role)); } catch (Exception ignored) {}
            String joinedAt = pr.getString("joinedAt", null);
            if (joinedAt != null) p.getParty().setJoinedAt(parseInstant(joinedAt));
        }

        // claims
        if (yaml.isConfigurationSection("claims")) {
            var c = yaml.getConfigurationSection("claims");
            p.getClaims().setOwned(c.getString("owned", null));
            for (Object o : c.getList("trusted", List.of())) if (o instanceof String s) p.getClaims().getTrusted().add(s);
            for (Object o : c.getList("blocked", List.of())) if (o instanceof String s) p.getClaims().getBlocked().add(s);
        }

        // titles
        if (yaml.isConfigurationSection("titles")) {
            var t = yaml.getConfigurationSection("titles");
            for (Object o : t.getList("owned", List.of())) if (o instanceof String s) p.getTitles().getOwned().add(s);
            String active = t.getString("active", null);
            if (active != null && p.getTitles().getOwned().contains(active)) p.getTitles().setActive(active);
        }

        // achievements
        for (Object o : yaml.getList("achievements", List.of())) {
            if (o instanceof String s) p.getAchievements().getEarned().add(s);
        }

        // mail
        if (yaml.isList("mail")) {
            for (var entryObj : yaml.getList("mail", List.of())) {
                ConfigurationSection ms = toSection(entryObj);
                var mi = new MailItem();
                String idStr = ms.getString("id", null);
                if (idStr != null) try { mi.setId(UUID.fromString(idStr)); } catch (Exception ignored) {}
                String fromStr = ms.getString("from", null);
                if (fromStr != null) try { mi.setFrom(UUID.fromString(fromStr)); } catch (Exception ignored) {}
                mi.setFromName(ms.getString("fromName", null));
                mi.setSubject(ms.getString("subject", ""));
                mi.setBody(ms.getString("body", ""));
                String sentAt = ms.getString("sentAt", null);
                if (sentAt != null) mi.setSentAt(parseInstant(sentAt));
                String readAt = ms.getString("readAt", null);
                if (readAt != null) mi.setReadAt(parseInstant(readAt));
                mi.setArchived(ms.getBoolean("archived", false));
                mi.setDeleted(ms.getBoolean("deleted", false));
                for (Object o : ms.getList("tags", List.of())) if (o instanceof String s) mi.getTags().add(s);
                p.getMail().getAll().add(mi);
            }
        }

        return p;
    }

    static YamlConfiguration encode(PlayerProfile p) {
        YamlConfiguration yaml = new YamlConfiguration();

        yaml.set("schema", CURRENT_SCHEMA);
        yaml.set("uuid", p.getUuid().toString());
        yaml.set("name", p.getName());
        if (p.getFirstJoin() != null) yaml.set("firstJoin", p.getFirstJoin().toString());
        if (p.getLastSeen()  != null) yaml.set("lastSeen",  p.getLastSeen().toString());
        if (p.getLastIp()    != null) yaml.set("lastIp",    p.getLastIp().getHostAddress());

        // professions
        for (var e : p.getProfessions().entrySet()) {
            String base = "professions." + e.getKey().name();
            yaml.set(base + ".level", e.getValue().getLevel());
            yaml.set(base + ".xp",    e.getValue().getXp());
        }

        // economy
        yaml.set("economy.balance", p.getEconomy().getBalance());

        // battle pass
        yaml.set("battlePass.seasonId", p.getBattlePass().getSeasonId());
        yaml.set("battlePass.tier",     p.getBattlePass().getTier());
        yaml.set("battlePass.xp",       p.getBattlePass().getXp());
        yaml.set("battlePass.isPremium", p.getBattlePass().isPremium());
        if (!p.getBattlePass().getClaimedRewards().isEmpty()) {
            yaml.set("battlePass.claimedRewards", List.copyOf(p.getBattlePass().getClaimedRewards()));
        }

        // social
        yaml.set("social.friends", p.getSocial().getFriends().stream().map(UUID::toString).toList());
        yaml.set("social.ignored", p.getSocial().getIgnored().stream().map(UUID::toString).toList());

        // stats
        yaml.set("stats.kills", p.getStats().getKills());
        yaml.set("stats.deaths", p.getStats().getDeaths());

        // moderation
        yaml.set("moderation.mutes", p.getModeration().getMutes());
        yaml.set("moderation.warns", p.getModeration().getWarns());
        yaml.set("moderation.kicks", p.getModeration().getKicks());
        yaml.set("moderation.bans",  p.getModeration().getBans());
        yaml.set("moderation.isMuted",  p.getModeration().isMuted());
        yaml.set("moderation.isFrozen", p.getModeration().isFrozen());
        yaml.set("moderation.isBanned", p.getModeration().isBanned());

        // party
        if (p.getParty().getPartyId() != null) yaml.set("party.partyId", p.getParty().getPartyId().toString());
        if (p.getParty().getRole() != null)    yaml.set("party.role",    p.getParty().getRole().name());
        if (p.getParty().getJoinedAt() != null) yaml.set("party.joinedAt", p.getParty().getJoinedAt().toString());

        // claims
        yaml.set("claims.owned",   p.getClaims().getOwned());
        yaml.set("claims.trusted", List.copyOf(p.getClaims().getTrusted()));
        yaml.set("claims.blocked", List.copyOf(p.getClaims().getBlocked()));

        // titles
        yaml.set("titles.owned", List.copyOf(p.getTitles().getOwned()));
        yaml.set("titles.active", p.getTitles().getActive());

        // achievements
        yaml.set("achievements", List.copyOf(p.getAchievements().getEarned()));

        // mail
        var out = new java.util.ArrayList<java.util.Map<String, Object>>();
        for (var mi : p.getMail().getAll()) {
            var m = new java.util.LinkedHashMap<String, Object>();
            if (mi.getId() != null)   m.put("id", mi.getId().toString());
            if (mi.getFrom() != null) m.put("from", mi.getFrom().toString());
            if (mi.getFromName() != null) m.put("fromName", mi.getFromName());
            m.put("subject", mi.getSubject());
            m.put("body", mi.getBody());
            if (mi.getSentAt() != null) m.put("sentAt", mi.getSentAt().toString());
            if (mi.getReadAt() != null) m.put("readAt", mi.getReadAt().toString());
            m.put("archived", mi.isArchived());
            m.put("deleted", mi.isDeleted());
            if (!mi.getTags().isEmpty()) m.put("tags", List.copyOf(mi.getTags()));
            out.add(m);
        }
        yaml.set("mail", out);

        return yaml;
    }

    private static Instant parseInstant(String s) {
        try { return Instant.parse(s); } catch (Exception e) { return null; }
    }

    private static void migrateInPlace(YamlConfiguration yaml, int fromSchema) {
        // Fill defaults for new fields as schemas grow.
        if (fromSchema < 6) {
            var m = yaml.getConfigurationSection("moderation");
            if (m == null) m = yaml.createSection("moderation");
            if (!m.contains("isMuted"))  m.set("isMuted", false);
            if (!m.contains("isFrozen")) m.set("isFrozen", false);
            if (!m.contains("isBanned")) m.set("isBanned", false);
        }
        yaml.set("schema", CURRENT_SCHEMA);
    }

    /** Normalize map/list entries when iterating a list-of-sections. */
    private static ConfigurationSection toSection(Object obj) {
        if (obj instanceof ConfigurationSection cs) return cs;
        var y = new YamlConfiguration();
        if (obj instanceof java.util.Map<?, ?> map) {
            for (var e : map.entrySet()) y.set(String.valueOf(e.getKey()), e.getValue());
        }
        return y;
    }
}
