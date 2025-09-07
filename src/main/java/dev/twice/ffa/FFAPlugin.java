package dev.twice.ffa;

import dev.rollczi.litecommands.LiteCommands;
import dev.rollczi.litecommands.bukkit.LiteBukkitFactory;
import dev.twice.ffa.commands.KitCommand;
import dev.twice.ffa.commands.KitsCommand;
import dev.twice.ffa.configuration.ConfigurationManager;
import dev.twice.ffa.database.KitDatabase;
import dev.twice.ffa.items.ItemManager;
import dev.twice.ffa.items.listeners.ItemListener;
import dev.twice.ffa.kits.KitManager;
import dev.twice.ffa.kits.listeners.KitInventoryListener;
import dev.twice.ffa.kits.listeners.KitPlayerListener;
import lombok.Getter;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class FFAPlugin extends JavaPlugin {

    @Getter
    private static FFAPlugin instance;

    @Getter
    private ConfigurationManager configurationManager;

    @Getter
    private KitDatabase kitDatabase;

    @Getter
    private KitManager kitManager;

    @Getter
    private ItemManager itemManager;

    private LiteCommands<CommandSender> liteCommands;

    @Override
    public void onEnable() {
        instance = this;

        configurationManager = new ConfigurationManager(this);
        kitDatabase = new KitDatabase(this);
        kitManager = new KitManager(this);
        itemManager = new ItemManager(this);

        kitDatabase.initialize();
        kitManager.loadKits();

        registerCommands();
        registerListeners();
    }

    @Override
    public void onDisable() {
        if (kitDatabase != null) {
            kitDatabase.shutdown();
        }
        if (liteCommands != null) {
            liteCommands.unregister();
        }
    }

    private void registerCommands() {
        liteCommands = LiteBukkitFactory.builder("ffa", this)
                .commands(
                        new KitCommand(this),
                        new KitsCommand(this)
                )
                .build();
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new KitInventoryListener(), this);
        getServer().getPluginManager().registerEvents(new KitPlayerListener(), this);
        getServer().getPluginManager().registerEvents(new ItemListener(this), this);
    }

    public void reload() {
        configurationManager.reload();
        itemManager.loadItems();
    }
}