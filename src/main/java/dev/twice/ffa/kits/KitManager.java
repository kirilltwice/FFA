package dev.twice.ffa.kits;

import dev.twice.ffa.FFAPlugin;
import dev.twice.ffa.kits.objects.KitData;
import dev.twice.ffa.kits.objects.Layout;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

@RequiredArgsConstructor
public class KitManager {

    private final FFAPlugin plugin;
    private final Map<String, KitData> kits = new HashMap<>();
    private final Map<String, Long> cooldowns = new HashMap<>();

    public void loadKits() {
        List<KitData> loadedKits = plugin.getKitDatabase().loadKits();
        for (KitData kit : loadedKits) {
            kits.put(kit.getId(), kit);
        }

        List<Layout> loadedLayouts = plugin.getKitDatabase().loadLayouts();
        for (Layout layout : loadedLayouts) {
            KitData kit = kits.get(layout.getKit());
            if (kit != null) {
                kit.putLayout(layout);
            }
        }
    }

    @NotNull
    public Set<String> getAllowedKits(@NotNull CommandSender sender) {
        Set<String> allowedKits = new HashSet<>();
        for (String kitName : kits.keySet()) {
            if (sender.hasPermission("ffa.kit." + kitName)) {
                allowedKits.add(kitName);
            }
        }
        return allowedKits;
    }

    @Nullable
    public KitData getKit(@NotNull String kitName) {
        return kits.get(kitName);
    }

    public void addKit(@NotNull KitData data) {
        kits.put(data.getId(), data);
    }

    public void deleteKit(@NotNull String name) {
        kits.remove(name);
    }

    @NotNull
    public Map<String, KitData> getKits() {
        return kits;
    }

    public boolean checkCooldown(@NotNull Player player) {
        int cooldownTime = plugin.getConfigurationManager().getConfig().getInt("kits.cooldown", 5);
        String playerName = player.getName();

        if (cooldowns.containsKey(playerName)) {
            long left = cooldowns.get(playerName) / 1000L + cooldownTime - System.currentTimeMillis() / 1000L;
            if (left > 0L) {
                return false;
            }
        }
        cooldowns.put(playerName, System.currentTimeMillis());
        return true;
    }

    public void putLayout(@NotNull Layout layout) {
        KitData kitData = getKit(layout.getKit());
        if (kitData != null) {
            kitData.putLayout(layout);
        }
    }

    public boolean hasLayout(@NotNull String user, @NotNull String kit) {
        KitData kitData = getKit(kit);
        return kitData != null && kitData.getLayout(user) != null;
    }

    @Nullable
    public Layout getLayout(@NotNull String user, @NotNull String kit) {
        KitData kitData = getKit(kit);
        return kitData != null ? kitData.getLayout(user) : null;
    }
}
