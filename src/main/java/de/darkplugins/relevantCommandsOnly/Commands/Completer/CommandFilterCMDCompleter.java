package de.darkplugins.relevantCommandsOnly.Commands.Completer;

import de.darkplugins.relevantCommandsOnly.Models.PlayerMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.List;

import static de.darkplugins.relevantCommandsOnly.Config.Savings.PLS.*;

public class CommandFilterCMDCompleter implements TabCompleter {

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> suggestions = new ArrayList<>();

        suggestions.add(PM_OTHER_MODE);
        if(args.length > 1) {
            suggestions.add(PM_OTHER_INFO);
            suggestions.add(PlayerMode.DEFAULT);
            suggestions.add(PlayerMode.EVERYTHING);
            suggestions.add(PlayerMode.BLACKLIST);
            suggestions.add(PlayerMode.WHITELIST);
        }

        return suggestions;
    }
}
