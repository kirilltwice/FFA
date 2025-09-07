package dev.twice.ffa.configuration.impl;

import dev.twice.ffa.configuration.BaseConfiguration;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public class ConfigConfiguration extends BaseConfiguration {
    public ConfigConfiguration(@NotNull Plugin plugin) {
        super("config.yml", plugin);
        load();
    }

    @Override
    public void reload() {
        super.reload();
    }
}