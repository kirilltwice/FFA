package dev.twice.ffa.kits.data;

import dev.twice.ffa.FFAPlugin;
import dev.twice.ffa.kits.objects.KitData;
import dev.twice.ffa.kits.serialization.SerializationUtils;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class KitDataManager {

    private final FFAPlugin plugin;
    private final File dataFolder;

    public KitDataManager(@NotNull FFAPlugin plugin) {
        this.plugin = plugin;
        this.dataFolder = new File(plugin.getDataFolder(), "data");
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }
    }

    public void saveKit(@NotNull KitData kit) {
        File kitFile = new File(dataFolder, kit.getId() + ".yml");
        YamlConfiguration config = new YamlConfiguration();

        try {
            config.set("name", kit.getId());
            config.set("contents", SerializationUtils.itemStackArrayToBase64(kit.getContents()));
            config.save(kitFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Nullable
    public KitData loadKit(@NotNull String kitName) {
        File kitFile = new File(dataFolder, kitName + ".yml");
        if (!kitFile.exists()) {
            return null;
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(kitFile);
        try {
            String name = config.getString("name");
            String contents = config.getString("contents");
            if (name != null && contents != null) {
                ItemStack[] items = SerializationUtils.itemStackArrayFromBase64(contents);
                return new KitData(name, items);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<KitData> loadAllKits() {
        List<KitData> kits = new ArrayList<>();
        File[] files = dataFolder.listFiles((dir, name) -> name.endsWith(".yml"));

        if (files != null) {
            for (File file : files) {
                String kitName = file.getName().replace(".yml", "");
                KitData kit = loadKit(kitName);
                if (kit != null) {
                    kits.add(kit);
                }
            }
        }
        return kits;
    }

    public void deleteKit(@NotNull String kitName) {
        File kitFile = new File(dataFolder, kitName + ".yml");
        if (kitFile.exists()) {
            kitFile.delete();
        }
    }

    public boolean kitExists(@NotNull String kitName) {
        File kitFile = new File(dataFolder, kitName + ".yml");
        return kitFile.exists();
    }
}