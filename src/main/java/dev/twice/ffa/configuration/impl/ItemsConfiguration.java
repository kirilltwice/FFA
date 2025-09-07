package dev.twice.ffa.configuration.impl;

import dev.twice.ffa.configuration.BaseConfiguration;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public class ItemsConfiguration extends BaseConfiguration {
    public ItemsConfiguration(@NotNull Plugin plugin) {
        super("items.yml", plugin);
        load();
    }

    @Override
    public void reload() {
        super.reload();
    }
}