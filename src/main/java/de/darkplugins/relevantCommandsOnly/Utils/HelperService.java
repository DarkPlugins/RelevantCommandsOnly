package de.darkplugins.relevantCommandsOnly.Utils;

import de.darkplugins.relevantCommandsOnly.Models.PlayerMode;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import static de.darkplugins.relevantCommandsOnly.Config.Savings.PCS.*;
import static de.darkplugins.relevantCommandsOnly.Config.Savings.PLS.*;

public class HelperService {

    public static String getModeFromString(String modeStr) {
        if (modeStr == null) return PlayerMode.DEFAULT;

        return modeStr;
        /*
        return switch (modeStr.toUpperCase()) {
            case "EVERYTHING" -> PlayerMode.EVERYTHING;
            case "BLACKLIST" -> PlayerMode.BLACKLIST;
            case "WHITELIST" -> PlayerMode.WHITELIST;
            default -> PlayerMode.DEFAULT;
        };*/
    }

    public static String getString(FileConfiguration config, String path) {
        return config.getString(path);
    }

    public static String getColoredString(FileConfiguration config, String path) {
        return ColorFormat.translateColor("§f" + getString(config, path));
    }

    public static void getCommandInfo(Player player) {
        String playerMode = DBService.GetPlayerMode(player.getUniqueId());
        player.sendMessage(Prefix + INFO_SEPARATOR);
        player.sendMessage(Prefix + INFO_CURRENT_MODE.replace("{mode}", playerMode));
        player.sendMessage(Prefix + INFO_MODE_TITLE);
        player.sendMessage(Prefix + INFO_MODE_DEFAULT.replace("{MODE_DEFAULT}", PlayerMode.DEFAULT));
        player.sendMessage(Prefix + INFO_MODE_EVERYTHING.replace("{MODE_EVERYTHING}", PlayerMode.EVERYTHING));
        player.sendMessage(Prefix + INFO_MODE_BLACKLIST.replace("{MODE_BLACKLIST}", PlayerMode.BLACKLIST));
        player.sendMessage(Prefix + INFO_MODE_WHITELIST.replace("{MODE_WHITELIST}", PlayerMode.WHITELIST));
        player.sendMessage(Prefix + INFO_SEPARATOR);
        if (EnablePersonalSettings && player.hasPermission(PersonalSettingsPermission)) {
            player.sendMessage(Prefix + INFO_COMMANDS_TITLE);
            player.sendMessage(Prefix + INFO_COMMANDS_LINE1);
            player.sendMessage(Prefix + INFO_COMMANDS_LINE2);
            player.sendMessage(Prefix + INFO_COMMANDS_LINE3);
            player.sendMessage(Prefix + INFO_SEPARATOR);
        }
    }

    @SuppressWarnings("deprecation")
    public static String getCurrentVersion(JavaPlugin plugin) {
        return plugin.getDescription().getVersion();
    }
}
