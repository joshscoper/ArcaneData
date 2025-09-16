package com.aleandarcana.survival.listeners;

import com.aleandarcana.survival.core.PlayerDataService;
import com.aleandarcana.survival.api.model.PlayerProfile;
import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.net.InetAddress;
import java.time.Instant;
import java.util.Optional;

public final class JoinQuitListener implements Listener {

    private final Plugin plugin;
    private final PlayerDataService data;
    private final boolean verbose;

    public JoinQuitListener(Plugin plugin, PlayerDataService data) {
        this.plugin = plugin;
        this.data = data;
        this.verbose = plugin.getConfig().getBoolean("debug.verbose-logging", false);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player bPlayer = event.getPlayer();

        // Load or create profile
        PlayerProfile profile = data.getOrCreate(bPlayer);

        // Update core identity fields
        profile.setName(bPlayer.getName());
        profile.setLastSeen(Instant.now());

        // First join if not already set (handles migrated players)
        if (profile.getFirstJoin() == null) {
            profile.setFirstJoin(Instant.now());
        }

        // Best-effort IP capture (can be null if behind certain proxies)
        try {
            if (bPlayer.getAddress() != null && bPlayer.getAddress().getAddress() != null) {
                InetAddress ip = bPlayer.getAddress().getAddress();
                profile.setLastIp(ip);
            }
        } catch (Exception ignored) {}

        // Persist asynchronously
        data.save(bPlayer.getUniqueId());

        if (verbose) {
            plugin.getServer().getConsoleSender().sendMessage(
                    ChatColor.DARK_AQUA + "[ArcaneData] Loaded/updated profile for " +
                            ChatColor.WHITE + bPlayer.getName() + ChatColor.GRAY + " (" + bPlayer.getUniqueId() + ")"
            );
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player bPlayer = event.getPlayer();

        Optional<PlayerProfile> opt = data.get(bPlayer.getUniqueId());
        if (opt.isEmpty()) return;

        PlayerProfile profile = opt.get();
        profile.setLastSeen(Instant.now());

        // Persist asynchronously
        data.save(bPlayer.getUniqueId());

        if (verbose) {
            plugin.getServer().getConsoleSender().sendMessage(
                    ChatColor.DARK_AQUA + "[ArcaneData] Saved profile on quit for " +
                            ChatColor.WHITE + bPlayer.getName() + ChatColor.GRAY + " (" + bPlayer.getUniqueId() + ")"
            );
        }
    }
}
