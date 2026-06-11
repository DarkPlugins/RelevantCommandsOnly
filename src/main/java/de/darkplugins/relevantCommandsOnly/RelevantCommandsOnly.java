package de.darkplugins.relevantCommandsOnly;

import de.darkplugins.relevantCommandsOnly.Commands.CommandFilterCMD;
import de.darkplugins.relevantCommandsOnly.Commands.Completer.CommandFilterCMDCompleter;
import de.darkplugins.relevantCommandsOnly.Config.ConfigHandler;
import de.darkplugins.relevantCommandsOnly.Listener.CommandFilter;
import de.darkplugins.relevantCommandsOnly.Listener.JoinListener;
import de.darkplugins.relevantCommandsOnly.Updater.UpdateChecker;
import de.darkplugins.relevantCommandsOnly.Utils.DBService;
import de.darkplugins.relevantCommandsOnly.Utils.ExceptionHelper;
import de.darkplugins.relevantCommandsOnly.Utils.HelperService;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandMap;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Field;
import java.util.Objects;

import static de.darkplugins.relevantCommandsOnly.Config.Savings.PCS.*;
import static de.darkplugins.relevantCommandsOnly.Config.Savings.PLS.*;

public final class RelevantCommandsOnly extends JavaPlugin {

    private static final int SpigotResourceId = 114097;
    public static final String SpigotDownload = "https://www.spigotmc.org/resources/<placeholder>/";

    @Override
    public void onEnable() {
        try {
            // Load config
            new ConfigHandler(this);

            // Ensure database is loaded
            new DBService(this);

            // Get all commands
            Field field = Bukkit.getServer().getClass().getDeclaredField("commandMap");
            field.setAccessible(true);
            CommandMap commandMap = (CommandMap) field.get(Bukkit.getServer());

            // Update check and registering listeners & commands
            new UpdateChecker(this, SpigotResourceId).getVersion(versionNew -> {
                Bukkit.getScheduler().runTask(this, () -> {
                    boolean updateAvailable = false;
                    String updateInfoMessage;
                    if(CheckForUpdates) {
                        String VersionCurrent = HelperService.getCurrentVersion(this);
                        if (VersionCurrent.compareTo(versionNew) >= 0) {
                            updateInfoMessage = SYS_VERSION_NEWEST;
                        } else {
                            updateInfoMessage = SYS_VERSION_OUTDATED.replace("{version}", versionNew);
                            updateAvailable = true;
                        }
                    } else {
                        updateInfoMessage = SYS_VERSION_DISABLED;
                    }

                    // Register listeners
                    getServer().getPluginManager().registerEvents(new CommandFilter(commandMap), this);
                    getServer().getPluginManager().registerEvents(new JoinListener(updateAvailable, versionNew), this);

                    // Register commands
                    Objects.requireNonNull(getCommand("relevantcommandsonly")).setExecutor(new CommandFilterCMD());
                    Objects.requireNonNull(getCommand("relevantcommandsonly")).setTabCompleter(new CommandFilterCMDCompleter());

                    Bukkit.getConsoleSender().sendMessage("§f /$$$$$$$   /$$$$$$   /$$$$$$ ");
                    Bukkit.getConsoleSender().sendMessage("§f| $$__  $$ /$$__  $$ /$$__  $$");
                    Bukkit.getConsoleSender().sendMessage("§f| $$  \\ $$| $$  \\__/| $$  \\ $$");
                    Bukkit.getConsoleSender().sendMessage("§f| $$$$$$$/| $$      | $$  | $$");
                    Bukkit.getConsoleSender().sendMessage("§f| $$__  $$| $$      | $$  | $$");
                    Bukkit.getConsoleSender().sendMessage("§f| $$  \\ $$| $$    $$| $$  | $$");
                    Bukkit.getConsoleSender().sendMessage("§f| $$  | $$|  $$$$$$/|  $$$$$$/");
                    Bukkit.getConsoleSender().sendMessage("§f|__/  |__/ \\______/  \\______/ ");
                    Bukkit.getConsoleSender().sendMessage("§f /$$");
                    Bukkit.getConsoleSender().sendMessage("§f| $$ RelevantCommandsOnly");
                    Bukkit.getConsoleSender().sendMessage("§f| $$");
                    Bukkit.getConsoleSender().sendMessage("§f| $$ " + SYS_INFO_VERSION.replace("{version}", HelperService.getCurrentVersion(this)));
                    Bukkit.getConsoleSender().sendMessage("§f| $$ " + SYS_INFO_UPDATES.replace("{updates}", updateInfoMessage));
                    if(updateAvailable) {
                        Bukkit.getConsoleSender().sendMessage("§f| $$ " + SYS_INFO_DOWNLOAD.replace("{download}", SpigotDownload));
                    }
                    Bukkit.getConsoleSender().sendMessage("§f|__/");
                });
            });
        } catch (Exception exception) {
            ExceptionHelper.CatchException(exception, SYS_ERROR_LOADING);
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    @Override
    public void onDisable() {
        Bukkit.getConsoleSender().sendMessage("§f| $$ RelevantCommandsOnly");
    }
}
