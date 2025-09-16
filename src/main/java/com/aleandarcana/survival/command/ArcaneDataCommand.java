package com.aleandarcana.survival.command;

import com.aleandarcana.survival.api.model.*;
import com.aleandarcana.survival.core.PlayerDataService;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.*;
import java.util.stream.Collectors;

public final class ArcaneDataCommand implements CommandExecutor, TabCompleter {

    private static final String PERM = "arcanedata.admin";

    private final Plugin plugin;
    private final PlayerDataService data;

    public ArcaneDataCommand(Plugin plugin, PlayerDataService data) {
        this.plugin = plugin;
        this.data = data;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission(PERM)) {
            sender.sendMessage(ChatColor.RED + "You lack permission: " + PERM);
            return true;
        }
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            help(sender, label);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        try {
            switch (sub) {
                case "info" -> {
                    requireArgs(sender, args, 2, label, "info <player>");
                    var target = resolveOffline(args[1]);
                    if (target == null) return true;
                    var p = data.get(target.getUniqueId()).orElse(null);
                    if (p == null) { sender.sendMessage(ChatColor.YELLOW + "No profile on disk for that player."); return true; }

                    sender.sendMessage(ChatColor.GOLD + "--- ArcaneData: " + ChatColor.WHITE + safeName(target) + ChatColor.GOLD + " ---");
                    sender.sendMessage(ChatColor.GRAY + "UUID: " + ChatColor.WHITE + target.getUniqueId());
                    sender.sendMessage(ChatColor.GRAY + "Schema: " + ChatColor.WHITE + p.getSchema());
                    sender.sendMessage(ChatColor.GRAY + "First/Last: " + ChatColor.WHITE + p.getFirstJoin() + ChatColor.GRAY + " / " + ChatColor.WHITE + p.getLastSeen());
                    sender.sendMessage(ChatColor.GRAY + "Professions:");
                    for (var e : p.getProfessions().entrySet()) {
                        sender.sendMessage("  " + ChatColor.WHITE + e.getKey().name() + ChatColor.GRAY + " -> lvl " +
                                ChatColor.WHITE + e.getValue().getLevel() + ChatColor.GRAY + ", xp " + ChatColor.WHITE + e.getValue().getXp());
                    }
                    sender.sendMessage(ChatColor.GRAY + "Balance: " + ChatColor.WHITE + p.getEconomy().getBalance());
                    sender.sendMessage(ChatColor.GRAY + "BattlePass: " + ChatColor.WHITE + p.getBattlePass().getSeasonId() +
                            ChatColor.GRAY + " / tier " + ChatColor.WHITE + p.getBattlePass().getTier() +
                            ChatColor.GRAY + " / xp " + ChatColor.WHITE + p.getBattlePass().getXp() +
                            ChatColor.GRAY + " / premium=" + ChatColor.WHITE + p.getBattlePass().isPremium());
                    sender.sendMessage(ChatColor.GRAY + "Social: " + ChatColor.WHITE + "friends=" + p.getSocial().getFriends().size() +
                            ChatColor.GRAY + " ignored=" + ChatColor.WHITE + p.getSocial().getIgnored().size());
                    sender.sendMessage(ChatColor.GRAY + "Stats: " + ChatColor.WHITE + "kills=" + p.getStats().getKills() +
                            ChatColor.GRAY + " deaths=" + ChatColor.WHITE + p.getStats().getDeaths());
                    sender.sendMessage(ChatColor.GRAY + "Moderation: " +
                            ChatColor.WHITE + "mutes=" + p.getModeration().getMutes() +
                            ChatColor.GRAY + " warns=" + ChatColor.WHITE + p.getModeration().getWarns() +
                            ChatColor.GRAY + " kicks=" + ChatColor.WHITE + p.getModeration().getKicks() +
                            ChatColor.GRAY + " bans=" + ChatColor.WHITE + p.getModeration().getBans() +
                            ChatColor.GRAY + " [muted=" + ChatColor.WHITE + p.getModeration().isMuted() +
                            ChatColor.GRAY + ", frozen=" + ChatColor.WHITE + p.getModeration().isFrozen() +
                            ChatColor.GRAY + ", banned=" + ChatColor.WHITE + p.getModeration().isBanned() + ChatColor.GRAY + "]");
                    sender.sendMessage(ChatColor.GRAY + "Claims: " + ChatColor.WHITE + "owned=" + p.getClaims().getOwned() +
                            ChatColor.GRAY + " trusted=" + ChatColor.WHITE + p.getClaims().getTrusted().size() +
                            ChatColor.GRAY + " blocked=" + ChatColor.WHITE + p.getClaims().getBlocked().size());
                    sender.sendMessage(ChatColor.GRAY + "Titles: " + ChatColor.WHITE + "active=" + p.getTitles().getActive() +
                            ChatColor.GRAY + " owned=" + ChatColor.WHITE + p.getTitles().getOwned().size());
                    sender.sendMessage(ChatColor.GRAY + "Achievements: " + ChatColor.WHITE + p.getAchievements().getEarned().size());
                    sender.sendMessage(ChatColor.GRAY + "Mail: " + ChatColor.WHITE + p.getMail().getAll().size() + " messages");
                }
                case "save" -> {
                    requireArgs(sender, args, 2, label, "save <player|all>");
                    if (args[1].equalsIgnoreCase("all")) {
                        data.flushAllSafe();
                        sender.sendMessage(ChatColor.GREEN + "Saved all cached profiles.");
                        return true;
                    }
                    var target = resolveOffline(args[1]);
                    if (target == null) return true;
                    data.save(target.getUniqueId());
                    sender.sendMessage(ChatColor.GREEN + "Saved " + safeName(target));
                }
                case "balance" -> {
                    requireArgs(sender, args, 3, label, "balance <player> <get|set|add> [amount]");
                    var target = resolveOffline(args[1]); if (target == null) return true;
                    var uuid = target.getUniqueId();
                    switch (args[2].toLowerCase(Locale.ROOT)) {
                        case "get" -> sender.sendMessage(ChatColor.YELLOW + "Balance" + ChatColor.GRAY + ": " + ChatColor.WHITE + data.getBalance(uuid));
                        case "set" -> {
                            requireArgs(sender, args, 4, label, "balance <player> set <amount>");
                            long amt = parseLong(args[3], "amount", sender); if (amt == Long.MIN_VALUE) return true;
                            data.setBalance(uuid, amt);
                            sender.sendMessage(ChatColor.GREEN + "Set balance of " + safeName(target) + " to " + amt);
                        }
                        case "add" -> {
                            requireArgs(sender, args, 4, label, "balance <player> add <amount>");
                            long delta = parseLong(args[3], "amount", sender); if (delta == Long.MIN_VALUE) return true;
                            data.setBalance(uuid, data.getBalance(uuid) + delta);
                            sender.sendMessage(ChatColor.GREEN + "Added " + delta + " to " + safeName(target));
                        }
                        default -> sender.sendMessage(ChatColor.RED + "Unknown balance op. Use get|set|add");
                    }
                }
                case "prof" -> {
                    // /adata prof set <player> <PROFESSION> <level> <xp>
                    requireArgs(sender, args, 6, label, "prof set <player> <PROFESSION> <level> <xp>");
                    if (!args[1].equalsIgnoreCase("set")) {
                        sender.sendMessage(ChatColor.RED + "Only 'set' supported currently."); return true;
                    }
                    var target = resolveOffline(args[2]); if (target == null) return true;
                    var prof = parseProfession(args[3], sender); if (prof == null) return true;
                    int lvl = parseInt(args[4], "level", sender, 1); if (lvl == Integer.MIN_VALUE) return true;
                    long xp = parseLong(args[5], "xp", sender); if (xp == Long.MIN_VALUE) return true;

                    data.setProfession(target.getUniqueId(), prof, lvl, xp);
                    sender.sendMessage(ChatColor.GREEN + "Set " + prof + " for " + safeName(target) + " -> lvl " + lvl + ", xp " + xp);
                }
                case "mod" -> {
                    // /adata mod set <player> <muted|frozen|banned> <true|false>
                    requireArgs(sender, args, 5, label, "mod set <player> <muted|frozen|banned> <true|false>");
                    if (!args[1].equalsIgnoreCase("set")) { sender.sendMessage(ChatColor.RED + "Use: mod set <player> <flag> <true|false>"); return true; }
                    var target = resolveOffline(args[2]); if (target == null) return true;
                    var m = data.moderation(target.getUniqueId()); if (m == null) { sender.sendMessage(ChatColor.YELLOW + "Profile not loaded."); return true; }
                    boolean value = parseBoolean(args[4], sender);

                    switch (args[3].toLowerCase(Locale.ROOT)) {
                        case "muted" -> m.setMuted(value);
                        case "frozen" -> m.setFrozen(value);
                        case "banned" -> m.setBanned(value);
                        default -> { sender.sendMessage(ChatColor.RED + "Unknown flag. Use muted|frozen|banned"); return true; }
                    }
                    data.save(target.getUniqueId());
                    sender.sendMessage(ChatColor.GREEN + "Set " + args[3].toLowerCase(Locale.ROOT) + "=" + value + " for " + safeName(target));
                }
                case "claims" -> {
                    // /adata claims <player> setOwned <id> | addTrusted <id> | addBlocked <id> | list
                    requireArgs(sender, args, 3, label, "claims <player> <op> [id]");
                    var target = resolveOffline(args[1]); if (target == null) return true;
                    var c = data.claims(target.getUniqueId()); if (c == null) { sender.sendMessage(ChatColor.YELLOW + "Profile not loaded."); return true; }
                    switch (args[2].toLowerCase(Locale.ROOT)) {
                        case "setowned" -> { requireArgs(sender, args, 4, label, "claims <player> setOwned <id>"); c.setOwned(args[3]); data.save(target.getUniqueId()); sender.sendMessage(ChatColor.GREEN + "Owned set."); }
                        case "addtrusted" -> { requireArgs(sender, args, 4, label, "claims <player> addTrusted <id>"); c.addTrusted(args[3]); data.save(target.getUniqueId()); sender.sendMessage(ChatColor.GREEN + "Trusted added."); }
                        case "addblocked" -> { requireArgs(sender, args, 4, label, "claims <player> addBlocked <id>"); c.addBlocked(args[3]); data.save(target.getUniqueId()); sender.sendMessage(ChatColor.GREEN + "Blocked added."); }
                        case "list" -> {
                            sender.sendMessage(ChatColor.GRAY + "Owned: " + ChatColor.WHITE + c.getOwned());
                            sender.sendMessage(ChatColor.GRAY + "Trusted: " + ChatColor.WHITE + String.join(", ", c.getTrusted()));
                            sender.sendMessage(ChatColor.GRAY + "Blocked: " + ChatColor.WHITE + String.join(", ", c.getBlocked()));
                        }
                        default -> sender.sendMessage(ChatColor.RED + "Unknown claims op. Use setOwned|addTrusted|addBlocked|list");
                    }
                }
                case "titles" -> {
                    // /adata titles <player> add <id> | setActive <id> | list
                    requireArgs(sender, args, 3, label, "titles <player> <add|setActive|list> [id]");
                    var target = resolveOffline(args[1]); if (target == null) return true;
                    var t = data.titles(target.getUniqueId()); if (t == null) { sender.sendMessage(ChatColor.YELLOW + "Profile not loaded."); return true; }
                    switch (args[2].toLowerCase(Locale.ROOT)) {
                        case "add" -> { requireArgs(sender, args, 4, label, "titles <player> add <titleId>"); t.addOwned(args[3]); data.save(target.getUniqueId()); sender.sendMessage(ChatColor.GREEN + "Title added."); }
                        case "setactive" -> {
                            requireArgs(sender, args, 4, label, "titles <player> setActive <titleId>");
                            try { t.setActive(args[3]); data.save(target.getUniqueId()); sender.sendMessage(ChatColor.GREEN + "Active title set."); }
                            catch (IllegalArgumentException ex) { sender.sendMessage(ChatColor.RED + ex.getMessage()); }
                        }
                        case "list" -> {
                            sender.sendMessage(ChatColor.GRAY + "Active: " + ChatColor.WHITE + t.getActive());
                            sender.sendMessage(ChatColor.GRAY + "Owned: " + ChatColor.WHITE + String.join(", ", t.getOwned()));
                        }
                        default -> sender.sendMessage(ChatColor.RED + "Unknown titles op. Use add|setActive|list");
                    }
                }
                case "ach" -> {
                    // /adata ach <player> add <id> | list
                    requireArgs(sender, args, 3, label, "ach <player> <add|list> [id]");
                    var target = resolveOffline(args[1]); if (target == null) return true;
                    var a = data.achievements(target.getUniqueId()); if (a == null) { sender.sendMessage(ChatColor.YELLOW + "Profile not loaded."); return true; }
                    switch (args[2].toLowerCase(Locale.ROOT)) {
                        case "add" -> { requireArgs(sender, args, 4, label, "ach <player> add <id>"); a.add(args[3]); data.save(target.getUniqueId()); sender.sendMessage(ChatColor.GREEN + "Achievement added."); }
                        case "list" -> sender.sendMessage(ChatColor.GRAY + "Achievements: " + ChatColor.WHITE + String.join(", ", a.getEarned()));
                        default -> sender.sendMessage(ChatColor.RED + "Unknown ach op. Use add|list");
                    }
                }
                case "mail" -> {
                    // /adata mail send <player> <subject>|<body with spaces>
                    // /adata mail inbox <player> [limit]
                    if (args.length < 3) { sender.sendMessage(ChatColor.RED + "Usage: mail <send|inbox> ..."); return true; }
                    var op = args[1].toLowerCase(Locale.ROOT);
                    switch (op) {
                        case "inbox" -> {
                            var target = resolveOffline(args[2]); if (target == null) return true;
                            int limit = 10;
                            if (args.length >= 4) {
                                int v = parseInt(args[3], "limit", sender, 1);
                                if (v == Integer.MIN_VALUE) return true;
                                limit = Math.max(1, Math.min(50, v));
                            }
                            var all = data.mail(target.getUniqueId()).getAll();
                            sender.sendMessage(ChatColor.GOLD + "Inbox of " + ChatColor.WHITE + safeName(target) +
                                    ChatColor.GRAY + " (" + Math.min(limit, all.size()) + "/" + all.size() + "):");
                            for (int i = 0; i < Math.min(limit, all.size()); i++) {
                                var m = all.get(i);
                                sender.sendMessage(ChatColor.GRAY + " - " + ChatColor.WHITE + "id=" + m.getId() +
                                        ChatColor.GRAY + " from " + ChatColor.WHITE + m.getFromName() +
                                        ChatColor.GRAY + " at " + ChatColor.WHITE + m.getSentAt() +
                                        ChatColor.GRAY + " sub=" + ChatColor.WHITE + trim(m.getSubject(), 40) +
                                        ChatColor.GRAY + " read=" + ChatColor.WHITE + (m.getReadAt() != null));
                            }
                        }
                        default -> sender.sendMessage(ChatColor.RED + "Unknown mail op. Use send|inbox");
                    }
                }
                default -> help(sender, label);
            }
        } catch (IllegalArgumentException ex) {
            sender.sendMessage(ChatColor.RED + ex.getMessage());
        } catch (Exception ex) {
            sender.sendMessage(ChatColor.RED + "An error occurred. See console.");
            plugin.getSLF4JLogger().error("ArcaneData command error", ex);
        }
        return true;
    }

    private void help(CommandSender s, String label) {
        s.sendMessage(ChatColor.GOLD + "/" + ChatColor.YELLOW + label + ChatColor.GRAY + " help");
        s.sendMessage(ChatColor.GOLD + "/" + ChatColor.YELLOW + label + ChatColor.WHITE + " info " + ChatColor.GRAY + "<player>");
        s.sendMessage(ChatColor.GOLD + "/" + ChatColor.YELLOW + label + ChatColor.WHITE + " balance " + ChatColor.GRAY + "<player> <get|set|add> [amount]");
        s.sendMessage(ChatColor.GOLD + "/" + ChatColor.YELLOW + label + ChatColor.WHITE + " prof " + ChatColor.GRAY + "set <player> <PROFESSION> <level> <xp>");
        s.sendMessage(ChatColor.GOLD + "/" + ChatColor.YELLOW + label + ChatColor.WHITE + " mod " + ChatColor.GRAY + "set <player> <muted|frozen|banned> <true|false>");
        s.sendMessage(ChatColor.GOLD + "/" + ChatColor.YELLOW + label + ChatColor.WHITE + " claims " + ChatColor.GRAY + "<player> <setOwned|addTrusted|addBlocked|list> [id]");
        s.sendMessage(ChatColor.GOLD + "/" + ChatColor.YELLOW + label + ChatColor.WHITE + " titles " + ChatColor.GRAY + "<player> <add|setActive|list> [id]");
        s.sendMessage(ChatColor.GOLD + "/" + ChatColor.YELLOW + label + ChatColor.WHITE + " ach " + ChatColor.GRAY + "<player> <add|list> [id]");
        s.sendMessage(ChatColor.GOLD + "/" + ChatColor.YELLOW + label + ChatColor.WHITE + " mail " + ChatColor.GRAY + "<send|inbox> ...");
        s.sendMessage(ChatColor.GOLD + "/" + ChatColor.YELLOW + label + ChatColor.WHITE + " save " + ChatColor.GRAY + "<player|all>");
    }

    // -------- tab complete --------
    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (!sender.hasPermission(PERM)) return List.of();
        if (args.length == 1) {
            return prefixFilter(args[0], List.of("help","info","balance","prof","mod","claims","titles","ach","mail","save"));
        }
        String a0 = args[0].toLowerCase(Locale.ROOT);
        switch (a0) {
            case "info","save" -> {
                if (args.length == 2) return onlineNames(args[1], true);
            }
            case "balance" -> {
                if (args.length == 2) return onlineNames(args[1], true);
                if (args.length == 3) return prefixFilter(args[2], List.of("get","set","add"));
            }
            case "prof" -> {
                if (args.length == 2) return prefixFilter(args[1], List.of("set"));
                if (args.length == 3) return onlineNames(args[2], true);
                if (args.length == 4) return prefixFilter(args[3], Arrays.stream(Profession.values()).map(Enum::name).toList());
            }
            case "mod" -> {
                if (args.length == 2) return prefixFilter(args[1], List.of("set"));
                if (args.length == 3) return onlineNames(args[2], true);
                if (args.length == 4) return prefixFilter(args[3], List.of("muted","frozen","banned"));
                if (args.length == 5) return prefixFilter(args[4], List.of("true","false"));
            }
            case "claims" -> {
                if (args.length == 2) return onlineNames(args[1], true);
                if (args.length == 3) return prefixFilter(args[2], List.of("setOwned","addTrusted","addBlocked","list"));
            }
            case "titles" -> {
                if (args.length == 2) return onlineNames(args[1], true);
                if (args.length == 3) return prefixFilter(args[2], List.of("add","setActive","list"));
            }
            case "ach" -> {
                if (args.length == 2) return onlineNames(args[1], true);
                if (args.length == 3) return prefixFilter(args[2], List.of("add","list"));
            }
            case "mail" -> {
                if (args.length == 2) return prefixFilter(args[1], List.of("send","inbox"));
                if (args.length == 3) return onlineNames(args[2], true);
            }
        }
        return List.of();
    }

    // -------- helpers --------

    private static void requireArgs(CommandSender s, String[] args, int min, String label, String usage) {
        if (args.length < min) throw new IllegalArgumentException("Usage: /" + label + " " + usage);
    }

    private OfflinePlayer resolveOffline(String token) {
        // online exact
        Player online = Bukkit.getPlayerExact(token);
        if (online != null) return online;

        // UUID
        try { return Bukkit.getOfflinePlayer(UUID.fromString(token)); } catch (Exception ignored) {}

        // offline by name (last seen)
        @SuppressWarnings("deprecation")
        OfflinePlayer off = Bukkit.getOfflinePlayer(token);
        if (off != null && (off.hasPlayedBefore() || off.isOnline())) return off;

        Bukkit.getConsoleSender().sendMessage(ChatColor.YELLOW + "[ArcaneData] Could not resolve player: " + token);
        return null;
    }

    private static String safeName(OfflinePlayer p) { return p.getName() != null ? p.getName() : p.getUniqueId().toString(); }

    private static int parseInt(String s, String name, CommandSender sender, int min) {
        try {
            int v = Integer.parseInt(s);
            if (v < min) { sender.sendMessage(ChatColor.RED + name + " must be >= " + min); return Integer.MIN_VALUE; }
            return v;
        } catch (NumberFormatException e) {
            sender.sendMessage(ChatColor.RED + "Invalid " + name + ": " + s);
            return Integer.MIN_VALUE;
        }
    }

    private static long parseLong(String s, String name, CommandSender sender) {
        try { return Long.parseLong(s); }
        catch (NumberFormatException e) { sender.sendMessage(ChatColor.RED + "Invalid " + name + ": " + s); return Long.MIN_VALUE; }
    }

    private static boolean parseBoolean(String s, CommandSender sender) {
        if (s.equalsIgnoreCase("true") || s.equalsIgnoreCase("false")) return Boolean.parseBoolean(s);
        sender.sendMessage(ChatColor.RED + "Expected true/false but got: " + s);
        throw new IllegalArgumentException("bad boolean");
    }

    private static Profession parseProfession(String s, CommandSender sender) {
        try { return Profession.valueOf(s.toUpperCase(Locale.ROOT)); }
        catch (IllegalArgumentException e) { sender.sendMessage(ChatColor.RED + "Unknown profession: " + s); return null; }
    }

    private static List<String> onlineNames(String prefix, boolean includeOfflineToken) {
        var base = Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toCollection(ArrayList::new));
        if (includeOfflineToken) base.add("all");
        return prefixFilter(prefix, base);
    }

    private static List<String> prefixFilter(String prefix, List<String> options) {
        String p = prefix == null ? "" : prefix.toLowerCase(Locale.ROOT);
        return options.stream().filter(o -> o.toLowerCase(Locale.ROOT).startsWith(p)).sorted().toList();
    }

    private static String trim(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, Math.max(0, max - 1)) + "…";
    }
}
