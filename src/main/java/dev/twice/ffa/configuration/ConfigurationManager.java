package dev.twice.ffa.configuration;

import dev.twice.ffa.configuration.impl.ConfigConfiguration;
import dev.twice.ffa.configuration.impl.ItemsConfiguration;
import dev.twice.ffa.configuration.impl.MessagesConfiguration;
import lombok.Getter;
import org.bukkit.plugin.Plugin;

@Getter
public class ConfigurationManager {

    private final ConfigConfiguration config;
    private final ItemsConfiguration items;
    private final MessagesConfiguration messages;

    public ConfigurationManager(Plugin plugin) {
        this.config = new ConfigConfiguration(plugin);
        this.items = new ItemsConfiguration(plugin);
        this.messages = new MessagesConfiguration(plugin);
    }

    public void reload() {
        config.reload();
        items.reload();
        messages.reload();
    }
}