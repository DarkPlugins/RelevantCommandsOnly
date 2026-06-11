package de.darkplugins.relevantCommandsOnly.Commands;

import de.darkplugins.relevantCommandsOnly.Models.PlayerMode;
import de.darkplugins.relevantCommandsOnly.Utils.DBService;
import de.darkplugins.relevantCommandsOnly.Utils.HelperService;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;

import java.util.List;

import static de.darkplugins.relevantCommandsOnly.Config.Savings.PCS.*;
import static de.darkplugins.relevantCommandsOnly.Config.Savings.PLS.*;

public class CommandFilterCMD implements CommandExecutor {

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String[] args) {

        if (!(sender instanceof Player player)) {
            return false;
        }

        if (args.length == 0) {
            HelperService.getCommandInfo(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("mode")) {
            if (args.length < 2) {
                HelperService.getCommandInfo(player);
                return true;
            }

            String mode = args[1];

            // Show info about modes
            if(mode.equals(PM_OTHER_INFO)) {
                HelperService.getCommandInfo(player);
                return true;
            }

            if (mode.equalsIgnoreCase(PlayerMode.DEFAULT)
                    || mode.equalsIgnoreCase(PlayerMode.EVERYTHING)
                    || mode.equalsIgnoreCase(PlayerMode.BLACKLIST)
                    || mode.equalsIgnoreCase(PlayerMode.WHITELIST)) {

                String playerMode = HelperService.getModeFromString(mode);
                if (DBService.SetPlayerMode(player.getUniqueId(), playerMode)) {
                    player.sendMessage(Prefix + CMD_MODE_SET.replace("{mode}", playerMode));
                    player.updateCommands();
                } else {
                    player.sendMessage(Prefix + CMD_MODE_ERROR);
                }
            } else {
                player.sendMessage(Prefix + CMD_MODE_INVALID);
            }

        } else if (args[0].equalsIgnoreCase("add")) {
            if (args.length < 2) {
                HelperService.getCommandInfo(player);
                return true;
            }
            String playerMode = DBService.GetPlayerMode(player.getUniqueId());
            String cmd = args[1];
            if (playerMode.equals(PlayerMode.WHITELIST) || playerMode.equals(PlayerMode.BLACKLIST)) {
                if (DBService.SetPlayerCommand(player.getUniqueId(), playerMode, cmd)) {
                    player.sendMessage(Prefix + CMD_ADD_SUCCESS.replace("{cmd}", cmd).replace("{mode}", playerMode));
                    player.updateCommands();
                } else {
                    player.sendMessage(Prefix + CMD_ADD_ERROR.replace("{cmd}", cmd));
                }
            } else {
                player.sendMessage(Prefix + CMD_ADD_NOT_ALLOWED.replace("{mode}", playerMode));
            }
        } else if (args[0].equalsIgnoreCase("remove")) {
            if (args.length < 2) {
                HelperService.getCommandInfo(player);
                return true;
            }

            String playerMode = DBService.GetPlayerMode(player.getUniqueId());
            String cmd = args[1];
            if (playerMode.equals(PlayerMode.WHITELIST) || playerMode.equals(PlayerMode.BLACKLIST)) {
                if (DBService.RemovePlayerCommand(player.getUniqueId(), playerMode, cmd)) {
                    player.sendMessage(Prefix + CMD_REMOVE_SUCCESS.replace("{cmd}", cmd).replace("{mode}", playerMode));
                    player.updateCommands();
                } else {
                    player.sendMessage(Prefix + CMD_REMOVE_ERROR.replace("{cmd}", cmd));
                }
            } else {
                player.sendMessage(Prefix + CMD_REMOVE_NOT_ALLOWED.replace("{mode}", playerMode));
            }

        } else if (args[0].equalsIgnoreCase("list")) {
            String playerMode = DBService.GetPlayerMode(player.getUniqueId());
            if (playerMode.equals(PlayerMode.WHITELIST) || playerMode.equals(PlayerMode.BLACKLIST)) {
                List<String> playerCommands = DBService.GetPlayerCommands(player.getUniqueId(), playerMode);
                player.sendMessage(Prefix + CMD_LIST_HEADER.replace("{mode}", playerMode));
                for (String cmd : playerCommands) {
                    player.sendMessage(Prefix + CMD_LIST_ENTRY.replace("{cmd}", cmd));
                }
            } else {
                player.sendMessage(Prefix + CMD_LIST_NOT_SUPPORTED.replace("{mode}", playerMode));
            }
        }

        return true;
    }
}
