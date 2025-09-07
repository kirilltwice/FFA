package dev.twice.ffa.configuration.impl;

import dev.twice.ffa.configuration.BaseConfiguration;
import dev.twice.ffa.util.ColorUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public class MessagesConfiguration extends BaseConfiguration {
    public MessagesConfiguration(@NotNull Plugin plugin) {
        super("messages.yml", plugin);
        load();
    }

    @Override
    public void reload() {
        super.reload();
    }

    public Component getMessage(@NotNull String path) {
        String message = super.getString(path);
        return message != null ? ColorUtil.color(message) : Component.empty();
    }

    @Override
    public String getString(@NotNull String path) {
        return super.getString(path);
    }
}