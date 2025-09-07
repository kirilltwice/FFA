package dev.twice.ffa.kits.listeners;

import dev.twice.ffa.kits.managers.EditorManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;

public class KitPlayerListener implements Listener {

    @EventHandler
    public void onQuit(@NotNull PlayerQuitEvent event) {
        EditorManager.removeEditor(event.getPlayer());
        KitInventoryListener.reset(event.getPlayer());
    }

    @EventHandler
    public void onMove(@NotNull PlayerMoveEvent event) {
        if (EditorManager.isEditor(event.getPlayer())) {
            event.setCancelled(true);
        }
    }
}