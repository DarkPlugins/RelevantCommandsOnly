package de.darkplugins.relevantCommandsOnly.Listener;

import de.darkplugins.relevantCommandsOnly.Models.PlayerMode;
import de.darkplugins.relevantCommandsOnly.Utils.DBService;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerCommandSendEvent;

import java.util.Iterator;
import java.util.List;

public class CommandFilter implements Listener {
    private final CommandMap CommandMap;

    //Pass maps of all commands
    public CommandFilter(CommandMap CommandMap) {
        this.CommandMap = CommandMap;
    }

    @EventHandler
    public void onCommandSend(PlayerCommandSendEvent event) {
        Player player = event.getPlayer();
        Iterator<String> it = event.getCommands().iterator();
        String playerMode = DBService.GetPlayerMode(player.getUniqueId());

        // Check for players mode and go through every command
        // Everything removes all commands for suggestion
        if(playerMode.equals(PlayerMode.EVERYTHING)) {
            while(it.hasNext()) {
                Command cmd = CommandMap.getCommand(it.next());
                if(cmd != null) {
                    it.remove();
                }
            }
        }
        // Whitelist only contains commands the player wants to appear
        // Blacklist contains all commands except the player doesn't want a specific command to appear
        else if(playerMode.equals(PlayerMode.WHITELIST) || playerMode.equals(PlayerMode.BLACKLIST)) {
            List<String> playerCommands = DBService.GetPlayerCommands(player.getUniqueId(), playerMode);
            while(it.hasNext()) {
                Command cmd = CommandMap.getCommand(it.next());
                if(cmd != null) {
                    String cmdName = cmd.getName();
                    List<String> aliases = cmd.getAliases();
                    boolean match = playerCommands.contains(cmdName) ||
                            aliases.contains(cmdName) ||
                            aliases.stream().anyMatch(playerCommands::contains);

                    if (playerMode.equals(PlayerMode.WHITELIST) && !match) {
                        it.remove();
                    } else if (playerMode.equals(PlayerMode.BLACKLIST) && match) {
                        it.remove();
                    }
                }
            }
        }
        // Default removes all commands the player doesn't have permission for
        else {
            while(it.hasNext()) {
                Command cmd = CommandMap.getCommand(it.next());
                if(cmd != null) {
                    if (cmd.getPermission() == null || !player.hasPermission(cmd.getPermission())) {

                        it.remove();
                    }
                }
            }
        }
    }
}
