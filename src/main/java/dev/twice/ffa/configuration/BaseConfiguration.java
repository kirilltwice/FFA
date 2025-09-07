package dev.twice.ffa.configuration;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;

public class BaseConfiguration extends YamlConfiguration {
    @NotNull
    private final String fileName;
    @NotNull
    private final Plugin plugin;
    @Nullable
    private File file;

    public BaseConfiguration(@NotNull String fileName, @NotNull Plugin plugin) {
        this.fileName = fileName;
        this.plugin = plugin;
    }

    public void load() {
        this.file = new File(plugin.getDataFolder(), fileName);
        if (!file.exists()) {
            plugin.getDataFolder().mkdirs();
            plugin.saveResource(fileName, true);
        }

        try {
            load(file);
        } catch (InvalidConfigurationException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void reload() {
        load();
    }

    public void save() {
        try {
            if (file != null) {
                save(file);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}