package uk.globeworks.worldedgefog.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import uk.globeworks.worldedgefog.WorldEdgeFog;

import java.util.List;

public final class WorldEdgeFogCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of("reload", "debug");

    private final WorldEdgeFog plugin;

    public WorldEdgeFogCommand(WorldEdgeFog plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("Usage: /worldedgefog reload|debug");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                plugin.reload();
                sender.sendMessage("WorldEdgeFog config reloaded.");
            }
            case "debug" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Only players can toggle debug readout.");
                    return true;
                }
                if (plugin.debugPlayers().remove(player.getUniqueId())) {
                    sender.sendMessage("WorldEdgeFog debug readout: off.");
                } else {
                    plugin.debugPlayers().add(player.getUniqueId());
                    sender.sendMessage("WorldEdgeFog debug readout: on.");
                }
            }
            default -> sender.sendMessage("Usage: /worldedgefog reload|debug");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return SUBCOMMANDS;
        }
        return List.of();
    }
}
