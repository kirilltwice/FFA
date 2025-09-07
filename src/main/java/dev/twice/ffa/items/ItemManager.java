package dev.twice.ffa.items;

import dev.twice.ffa.FFAPlugin;
import dev.twice.ffa.items.objects.CustomItem;
import dev.twice.ffa.util.ColorUtil;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ItemManager {

    private final FFAPlugin plugin;
    private final Map<String, CustomItem> items = new HashMap<>();

    public ItemManager(@NotNull FFAPlugin plugin) {
        this.plugin = plugin;
        loadItems();
    }

    public void loadItems() {
        items.clear();
        ConfigurationSection section = plugin.getConfigurationManager().getItems().getConfigurationSection("items");

        if (section == null) return;

        for (String key : section.getKeys(false)) {
            ConfigurationSection itemSection = section.getConfigurationSection(key);
            if (itemSection == null) continue;

            CustomItem customItem = new CustomItem();
            customItem.setId(key);
            customItem.setMaterial(Material.valueOf(itemSection.getString("item", "STONE").toUpperCase()));
            customItem.setName(itemSection.getString("name"));
            customItem.setLore(itemSection.getStringList("lore"));
            customItem.setSlot(itemSection.getInt("slot", -1));

            int amount = itemSection.getInt("amount", 1);
            if (amount < 1) amount = 1;
            customItem.setAmount(amount);

            customItem.setCustomModelData(itemSection.getInt("custom-model-data", -1));
            customItem.setRightClickCommand(itemSection.getString("right-click-command"));
            customItem.setLeftClickCommand(itemSection.getString("left-click-command"));
            customItem.setGlow(itemSection.getBoolean("glow", false));

            List<String> flags = itemSection.getStringList("flags");
            if (itemSection.getBoolean("hide-attributes", false)) {
                flags.add("hide_attributes");
            }
            customItem.setFlags(flags);

            Map<Enchantment, Integer> enchants = new HashMap<>();
            ConfigurationSection enchantSection = itemSection.getConfigurationSection("enchantments");
            if (enchantSection != null) {
                for (String enchant : enchantSection.getKeys(false)) {
                    Enchantment enchantment = Enchantment.getByName(enchant.toUpperCase());
                    if (enchantment != null) {
                        enchants.put(enchantment, enchantSection.getInt(enchant));
                    }
                }
            }
            customItem.setEnchantments(enchants);

            items.put(key, customItem);
        }
    }

    public ItemStack buildItem(@NotNull CustomItem customItem) {
        int amount = customItem.getAmount();
        if (amount < 1) amount = 1;

        ItemStack item = new ItemStack(customItem.getMaterial(), amount);
        ItemMeta meta = item.getItemMeta();

        if (meta == null) return item;

        if (customItem.getName() != null) {
            meta.displayName(ColorUtil.color(customItem.getName()));
        }

        if (customItem.getLore() != null && !customItem.getLore().isEmpty()) {
            List<net.kyori.adventure.text.Component> lore = new ArrayList<>();
            for (String line : customItem.getLore()) {
                lore.add(ColorUtil.color(line));
            }
            meta.lore(lore);
        }

        if (customItem.getCustomModelData() > 0) {
            meta.setCustomModelData(customItem.getCustomModelData());
        }

        for (String flag : customItem.getFlags()) {
            switch (flag.toLowerCase()) {
                case "hide_enchants":
                    meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
                    break;
                case "hide_attributes":
                    meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
                    break;
                case "hide_unbreakable":
                    meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);
                    break;
                case "hide_destroys":
                    meta.addItemFlags(ItemFlag.HIDE_DESTROYS);
                    break;
                case "hide_placed_on":
                    meta.addItemFlags(ItemFlag.HIDE_PLACED_ON);
                    break;
                case "hide_additional_tooltip":
                    meta.addItemFlags(ItemFlag.HIDE_ADDITIONAL_TOOLTIP);
                    break;
                case "hide_dye":
                    meta.addItemFlags(ItemFlag.HIDE_DYE);
                    break;
                case "hide_armor_trim":
                    meta.addItemFlags(ItemFlag.HIDE_ARMOR_TRIM);
                    break;
                case "hide_stored_enchants":
                    meta.addItemFlags(ItemFlag.HIDE_STORED_ENCHANTS);
                    break;
                case "hide_tooltip":
                    for (ItemFlag itemFlag : ItemFlag.values()) {
                        meta.addItemFlags(itemFlag);
                    }
                    break;
            }
        }

        item.setItemMeta(meta);

        for (Map.Entry<Enchantment, Integer> entry : customItem.getEnchantments().entrySet()) {
            item.addUnsafeEnchantment(entry.getKey(), entry.getValue());
        }

        if (customItem.isGlow() && customItem.getEnchantments().isEmpty()) {
            item.addUnsafeEnchantment(Enchantment.LURE, 1);
            ItemMeta glowMeta = item.getItemMeta();
            glowMeta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            item.setItemMeta(glowMeta);
        }

        return item;
    }

    public void giveItems(@NotNull Player player) {
        player.getInventory().clear();

        for (CustomItem customItem : items.values()) {
            ItemStack item = buildItem(customItem);

            if (customItem.getSlot() >= 0 && customItem.getSlot() < 41) {
                player.getInventory().setItem(customItem.getSlot(), item);
            } else {
                player.getInventory().addItem(item);
            }
        }

        player.updateInventory();
    }

    public CustomItem getItem(@NotNull String id) {
        return items.get(id);
    }

    public CustomItem getItemByStack(@NotNull ItemStack itemStack) {
        if (itemStack.getType() == Material.AIR) return null;

        for (CustomItem customItem : items.values()) {
            if (customItem.getMaterial() == itemStack.getType()) {
                ItemStack compare = buildItem(customItem);
                if (compare.isSimilar(itemStack)) {
                    return customItem;
                }
            }
        }
        return null;
    }
}