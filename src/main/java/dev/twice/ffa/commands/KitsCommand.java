package dev.twice.ffa.commands;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.permission.Permission;
import dev.rollczi.litecommands.suggestion.SuggestionContext;
import dev.rollczi.litecommands.suggestion.SuggestionResult;
import dev.twice.ffa.FFAPlugin;
import dev.twice.ffa.kits.objects.KitData;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
@Command(name = "kits")
public class KitsCommand {

    private final FFAPlugin plugin;

    @Execute
    public void list(@Context CommandSender sender) {
        Set<String> kits = plugin.getKitManager().getAllowedKits(sender);
        if (kits.isEmpty()) {
            sender.sendMessage(plugin.getConfigurationManager().getMessages().getString("kits.no-available"));
        } else {
            String message = plugin.getConfigurationManager().getMessages().getString("kits.list");
            sender.sendMessage(message.replace("{kits}", String.join(", ", kits)));
        }
    }

    @Execute(name = "create")
    @Permission("ffa.kits.admin.create")
    public void create(@Context Player player, @Arg("name") String kitName) {
        if (plugin.getKitManager().getKit(kitName) != null) {
            plugin.getKitDatabase().deleteLayouts(kitName);
        }

        KitData kitData = new KitData(player.getInventory(), kitName);
        plugin.getKitManager().addKit(kitData);
        plugin.getKitDatabase().insertKit(kitData);

        String message = plugin.getConfigurationManager().getMessages().getString("kits.created");
        player.sendMessage(message.replace("{kit}", kitName));
    }

    @Execute(name = "delete")
    @Permission("ffa.kits.admin.delete")
    public void delete(@Context CommandSender sender, @Arg("kit") String kitName) {
        plugin.getKitManager().deleteKit(kitName);
        plugin.getKitDatabase().deleteKit(kitName);
        plugin.getKitDatabase().deleteLayouts(kitName);

        String message = plugin.getConfigurationManager().getMessages().getString("kits.deleted");
        sender.sendMessage(message.replace("{kit}", kitName));
    }

    @Execute(name = "reload")
    @Permission("ffa.kits.admin.reload")
    public void reload(@Context CommandSender sender) {
        plugin.reload();
        plugin.getKitManager().loadKits();
        sender.sendMessage(plugin.getConfigurationManager().getMessages().getString("kits.reloaded"));
    }

    @Execute(name = "help")
    @Permission("ffa.kits.help")
    public void help(@Context CommandSender sender) {
        List<String> lines = plugin.getConfigurationManager().getMessages().getStringList("kits.help");
        for (String line : lines) {
            sender.sendMessage(line);
        }
    }

    public SuggestionResult suggest(SuggestionContext context, CommandSender sender) {
        if (context.getCurrent().equals("delete")) {
            return SuggestionResult.of(plugin.getKitManager().getKits().keySet());
        }
        return SuggestionResult.empty();
    }
}