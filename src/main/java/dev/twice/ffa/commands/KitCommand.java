package dev.twice.ffa.commands;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.optional.OptionalArg;
import dev.rollczi.litecommands.annotations.permission.Permission;
import dev.rollczi.litecommands.suggestion.SuggestionContext;
import dev.rollczi.litecommands.suggestion.SuggestionResult;
import dev.twice.ffa.FFAPlugin;
import dev.twice.ffa.kits.gui.impl.EditorGui;
import dev.twice.ffa.kits.gui.impl.PreviewGui;
import dev.twice.ffa.kits.managers.EditorManager;
import dev.twice.ffa.kits.objects.KitData;
import dev.twice.ffa.kits.objects.Layout;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@RequiredArgsConstructor
@Command(name = "kit")
public class KitCommand {

    private final FFAPlugin plugin;

    @Execute
    @Permission("ffa.kit.use")
    public void give(@Context Player player, @Arg("kit") String kitName, @OptionalArg Player target) {
        KitData kitData = plugin.getKitManager().getKit(kitName);

        if (kitData == null) {
            player.sendMessage(plugin.getConfigurationManager().getMessages().getString("kits.not-found"));
            return;
        }

        if (!player.hasPermission("ffa.kit." + kitName)) {
            player.sendMessage(plugin.getConfigurationManager().getMessages().getString("kits.no-access"));
            return;
        }

        Player receiver = target != null ? target : player;

        if (target != null && !player.hasPermission("ffa.kit.give")) {
            player.sendMessage(plugin.getConfigurationManager().getMessages().getString("no-permission"));
            return;
        }

        if (!plugin.getKitManager().checkCooldown(receiver)) {
            player.sendMessage(plugin.getConfigurationManager().getMessages().getString("kits.cooldown"));
            return;
        }

        Layout layout = kitData.getLayout(receiver.getName());
        kitData.save(receiver.getInventory(), layout);

        String message = plugin.getConfigurationManager().getMessages().getString("kits.received");
        receiver.sendMessage(message.replace("{kit}", kitName));

        if (target != null && target != player) {
            String giveMessage = plugin.getConfigurationManager().getMessages().getString("kits.given");
            player.sendMessage(giveMessage.replace("{kit}", kitName).replace("{player}", target.getName()));
        }
    }

    @Execute(name = "edit")
    @Permission("ffa.kit.edit")
    public void edit(@Context Player player, @Arg("kit") String kitName) {
        if (EditorManager.isEditor(player)) {
            return;
        }

        KitData kitData = plugin.getKitManager().getKit(kitName);
        if (kitData == null) {
            player.sendMessage(plugin.getConfigurationManager().getMessages().getString("kits.not-found"));
            return;
        }

        if (!player.hasPermission("ffa.kit." + kitName)) {
            player.sendMessage(plugin.getConfigurationManager().getMessages().getString("kits.edit-no-access"));
            return;
        }

        Layout layout = kitData.getLayout(player.getName());
        ItemStack[] contents = layout == null ? kitData.getContents() : layout.getContents();

        EditorGui gui = new EditorGui(player, kitName, contents, plugin);
        EditorManager.setEditor(player, gui);
        gui.open();

        player.sendMessage(plugin.getConfigurationManager().getMessages().getString("kits.edit-open"));
    }

    @Execute(name = "preview")
    @Permission("ffa.kit.preview")
    public void preview(@Context Player player, @Arg("kit") String kitName) {
        if (EditorManager.isEditor(player)) {
            return;
        }

        KitData kitData = plugin.getKitManager().getKit(kitName);
        if (kitData == null) {
            player.sendMessage(plugin.getConfigurationManager().getMessages().getString("kits.not-found"));
            return;
        }

        PreviewGui gui = new PreviewGui(player, kitData, plugin);
        gui.open();

        String message = plugin.getConfigurationManager().getMessages().getString("kits.preview-open");
        player.sendMessage(message.replace("{kit}", kitName));
    }

    public SuggestionResult suggest(SuggestionContext context, CommandSender sender) {
        if (context.getCurrent().equals("kit")) {
            return SuggestionResult.of(plugin.getKitManager().getAllowedKits(sender));
        }
        return SuggestionResult.empty();
    }
}