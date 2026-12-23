package dev.aidanbooth.superreport.commands.redeem;

import dev.aidanbooth.superreport.Main;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

// /unwarn <player> lists their warns to pick one to remove
public class UnwarnCommand implements CommandExecutor {
    private final Main plugin = Main.getPlugin(Main.class);

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.getMessageConfig().get("Commands.PlayersOnly"));
            return true;
        }
        if (args.length == 0) return false; // shows the usage

        plugin.getPunishmentService().openUnwarnMenu((Player) sender, plugin.getPunishmentService().findPlayerId(args[0]), args[0], 0);
        return true;
    }
}
