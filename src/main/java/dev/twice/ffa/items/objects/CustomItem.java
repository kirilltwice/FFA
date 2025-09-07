package dev.twice.ffa.items.objects;

import lombok.Data;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class CustomItem {
    private String id;
    private Material material;
    private String name;
    private List<String> lore = new ArrayList<>();
    private int slot = -1;
    private int amount = 1;
    private int customModelData = -1;
    private String rightClickCommand;
    private String leftClickCommand;
    private boolean glow = false;
    private List<String> flags = new ArrayList<>();
    private Map<Enchantment, Integer> enchantments = new HashMap<>();
}