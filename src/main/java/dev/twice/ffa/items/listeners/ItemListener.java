package dev.twice.ffa.items.listeners;

import dev.twice.ffa.FFAPlugin;
import dev.twice.ffa.items.objects.CustomItem;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;

public class ItemListener implements Listener {

    private final FFAPlugin plugin;

    public ItemListener(FFAPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getItemManager().giveItems(player);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (item == null) return;

        CustomItem customItem = plugin.getItemManager().getItemByStack(item);
        if (customItem == null) return;

        event.setCancelled(true);

        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (customItem.getRightClickCommand() != null) {
                player.performCommand(customItem.getRightClickCommand());
            }
        } else if (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK) {
            if (customItem.getLeftClickCommand() != null) {
                player.performCommand(customItem.getLeftClickCommand());
            }
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        ItemStack item = event.getItemDrop().getItemStack();
        CustomItem customItem = plugin.getItemManager().getItemByStack(item);

        if (customItem != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;

        ItemStack item = event.getCurrentItem();
        if (item == null) return;

        CustomItem customItem = plugin.getItemManager().getItemByStack(item);
        if (customItem != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onSwapHand(PlayerSwapHandItemsEvent event) {
        ItemStack mainHand = event.getMainHandItem();
        ItemStack offHand = event.getOffHandItem();

        if (mainHand != null) {
            CustomItem customItem = plugin.getItemManager().getItemByStack(mainHand);
            if (customItem != null) {
                event.setCancelled(true);
                return;
            }
        }

        if (offHand != null) {
            CustomItem customItem = plugin.getItemManager().getItemByStack(offHand);
            if (customItem != null) {
                event.setCancelled(true);
            }
        }
    }
}