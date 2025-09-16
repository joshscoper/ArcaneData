package com.aleandarcana.survival.core;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public final class Scheduler {
    private final Plugin plugin;

    public Scheduler(Plugin plugin) { this.plugin = plugin; }

    public void runRepeatingSync(long delay, long period, Runnable r) {
        Bukkit.getScheduler().runTaskTimer(plugin, r, delay, period);
    }

    public <T> CompletableFuture<T> supplyAsync(Supplier<T> supplier) {
        return CompletableFuture.supplyAsync(supplier);
    }

    public CompletableFuture<Void> runAsync(Runnable r) {
        return CompletableFuture.runAsync(r);
    }
}
