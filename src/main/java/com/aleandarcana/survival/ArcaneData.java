package com.aleandarcana.survival;

import com.aleandarcana.survival.api.PlayerDataAPI;
import com.aleandarcana.survival.command.ArcaneDataCommand;
import com.aleandarcana.survival.core.PlayerDataService;
import com.aleandarcana.survival.core.Scheduler;
import com.aleandarcana.survival.core.YamlStorage;
import com.aleandarcana.survival.listeners.JoinQuitListener;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.nio.file.Files;
import java.nio.file.Path;

public final class ArcaneData extends JavaPlugin implements PlayerDataAPI {

    private PlayerDataService service;
    private Scheduler scheduler;

    @Override
    public void onLoad() {
        Path dataDir = getDataFolder().toPath();
        try {
            Files.createDirectories(dataDir.resolve("players"));
        } catch (Exception e) {
            getSLF4JLogger().error("Failed to prepare data directories", e);
        }
    }

    @Override
    public void onEnable() {
        saveDefaultConfig(); // optional: autosave period, etc.

        this.scheduler = new Scheduler(this);
        var storage = new YamlStorage(this);
        this.service = new PlayerDataService(this, storage, scheduler);

        // Register the data API so other plugins can acquire it via ServicesManager
        getServer().getServicesManager().register(PlayerDataAPI.class, this, this, ServicePriority.Normal);

        // Autosave to reduce data loss risk
        service.startAutosaveTask();

        // Register arcanedata commands
        var cmd = getCommand("arcanedata");
        if (cmd != null) {
            var executor = new ArcaneDataCommand(this, service);
            cmd.setExecutor(executor);
            cmd.setTabCompleter(executor);
        }

        // Register event listeners
        getServer().getPluginManager().registerEvents(new JoinQuitListener(this, service), this);



        getSLF4JLogger().info("ArcaneData (data-backbone only) enabled.");
    }

    @Override
    public void onDisable() {
        try {
            service.flushAndShutdown();
        } catch (Exception e) {
            getSLF4JLogger().error("Error during shutdown", e);
        }
        // Unregister service
        getServer().getServicesManager().unregister(PlayerDataAPI.class, this);
        getSLF4JLogger().info("ArcaneData disabled.");
    }

    @Override
    public PlayerDataService data() {
        return service;
    }
}
