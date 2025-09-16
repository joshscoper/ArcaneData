package com.aleandarcana.survival.core;

import com.aleandarcana.survival.api.model.PlayerProfile;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Optional;
import java.util.UUID;

import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;

/** Thread-safe YAML file access with atomic writes and temp files. */
public final class YamlStorage {
    private final Plugin plugin;
    private final Path playersDir;

    public YamlStorage(Plugin plugin) {
        this.plugin = plugin;
        this.playersDir = plugin.getDataFolder().toPath().resolve("players");
    }

    public Optional<PlayerProfile> load(UUID uuid) {
        Path file = pathFor(uuid);
        if (!Files.exists(file)) return Optional.empty();
        try {
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(
                    Files.newBufferedReader(file, StandardCharsets.UTF_8));
            return Optional.of(ProfileCodec.decode(uuid, yaml));
        } catch (Exception e) {
            plugin.getSLF4JLogger().error("Failed to load profile {}", uuid, e);
            return Optional.empty();
        }
    }

    public void save(PlayerProfile profile) throws IOException {
        Path file = pathFor(profile.getUuid());
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");

        try (var writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            var yaml = ProfileCodec.encode(profile);
            writer.write(yaml.saveToString());
        }

        Files.move(tmp, file, ATOMIC_MOVE, REPLACE_EXISTING);
    }

    private Path pathFor(UUID uuid) {
        return playersDir.resolve(uuid.toString() + ".yml");
    }
}
