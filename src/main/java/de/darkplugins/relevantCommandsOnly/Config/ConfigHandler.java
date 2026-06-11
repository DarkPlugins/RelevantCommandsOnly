package de.darkplugins.relevantCommandsOnly.Config;

import de.darkplugins.relevantCommandsOnly.Models.PlayerMode;
import de.darkplugins.relevantCommandsOnly.RelevantCommandsOnly;
import de.darkplugins.relevantCommandsOnly.Utils.ExceptionHelper;
import de.darkplugins.relevantCommandsOnly.Utils.HelperService;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

import static de.darkplugins.relevantCommandsOnly.Config.Savings.PCS.*;
import static de.darkplugins.relevantCommandsOnly.Config.Savings.PLS.*;

public class ConfigHandler {
    private final RelevantCommandsOnly Plugin;
    private final File PluginFolder;

    public ConfigHandler(RelevantCommandsOnly plugin) {
        this.Plugin = plugin;
        this.PluginFolder = plugin.getDataFolder();
        setupConfigs();
    }

    public void setupConfigs() {
        preloadSettings();
        handleConfig("config.yml", "configs/", "");
        handleConfig("en.yml", "lang/", "lang/");
        handleConfig("de.yml", "lang/", "lang/");
        loadValues();
    }

    private void preloadSettings() {
        FileConfiguration config = YamlConfiguration.loadConfiguration(new File(PluginFolder, "config.yml"));

        // Check and set Backups
        String backupValue = config.getString("Backups");
        Backups = backupValue == null || Boolean.parseBoolean(backupValue);

        // Check and set Language
        String languageValue = config.getString("Language");
        Language = languageValue != null ? languageValue : "en";
    }

    private void handleConfig(String fileName, String internalPath, String subFolder) {
        try {
            // Make sure target-directory exists
            File targetDir = subFolder.isEmpty() ? PluginFolder : new File(PluginFolder, subFolder);
            boolean dirAlreadyExisted = targetDir.exists();
            if (!dirAlreadyExisted) {
                if (!targetDir.mkdirs()) {
                    throw new RuntimeException("Could not create directory " + targetDir.getAbsolutePath());
                }
            }

            File configFile = new File(targetDir, fileName);
            boolean fileAlreadyExisted = configFile.exists();
            InputStream internal = Plugin.getResource(internalPath + fileName);
            if (internal == null) {
                throw new RuntimeException("Could not load internal resource: " + internalPath + fileName);
            }

            if (!fileAlreadyExisted) {
                // First-time creation: copy the file directly with all comments
                try (OutputStream out = new FileOutputStream(configFile)) {
                    byte[] buffer = new byte[1024];
                    int length;
                    while ((length = internal.read(buffer)) > 0) {
                        out.write(buffer, 0, length);
                    }
                }
                return;
            }

            // If file existed already, continue with backup + patching
            FileConfiguration defaultConfig = YamlConfiguration.loadConfiguration(
                    new InputStreamReader(Objects.requireNonNull(Plugin.getResource(internalPath + fileName)))
            );
            FileConfiguration currentConfig = YamlConfiguration.loadConfiguration(configFile);

            // Going through every key to check if the file needs a fix
            boolean needsFix = false;
            for (String key : defaultConfig.getKeys(true)) {
                if (!currentConfig.contains(key)) {
                    needsFix = true;
                    break;
                }
            }

            // If the file needs a fix
            if (needsFix) {
                try {
                    // Create a backup of the old file if enabled
                    if (Backups) {
                        File backupDir = new File(PluginFolder, "backups");
                        if (!backupDir.exists()) {
                            if(!backupDir.mkdirs()) {
                                throw new RuntimeException("Could not create directory " + backupDir.getAbsolutePath());
                            }
                        }

                        String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
                        File backup = new File(backupDir, fileName.replace(".yml", "") + "_" + timestamp + ".yml");

                        // Saving the backup
                        currentConfig.save(backup);
                    }

                    // Adding the missing key(s)
                    for (String key : defaultConfig.getKeys(true)) {
                        if (!currentConfig.contains(key)) {
                            currentConfig.set(key, defaultConfig.get(key));
                        }
                    }

                    // Saving changes
                    currentConfig.save(configFile);
                } catch (Exception exception) {
                    ExceptionHelper.CatchException(exception);
                }
            }
        } catch (Exception exception) {
            ExceptionHelper.CatchException(exception);
        }
    }

    private void loadValues() {

        FileConfiguration fileConfig =
                YamlConfiguration.loadConfiguration(new File(PluginFolder, "config.yml"));

        FileConfiguration fileLang =
                YamlConfiguration.loadConfiguration(new File(PluginFolder, "lang/" + Language + ".yml"));

        // config
        Prefix = HelperService.getColoredString(fileConfig, "Prefix");
        Metrics = Boolean.parseBoolean(fileConfig.getString("Metrics"));
        FilterNullPermissions = Boolean.parseBoolean(fileConfig.getString("FilterNullPermissions"));
        EnablePersonalSettings = Boolean.parseBoolean(fileConfig.getString("EnablePersonalSettings"));
        PersonalSettingsPermission = HelperService.getColoredString(fileConfig, "PersonalSettingsPermission");
        CheckForUpdates = Boolean.parseBoolean(fileConfig.getString("CheckForUpdates"));

        // language mapping
        PlayerMode.DEFAULT = HelperService.getString(fileLang, "player_mode.default");
        PlayerMode.EVERYTHING = HelperService.getString(fileLang, "player_mode.everything");
        PlayerMode.BLACKLIST = HelperService.getString(fileLang, "player_mode.blacklist");
        PlayerMode.WHITELIST = HelperService.getString(fileLang, "player_mode.whitelist");

        PM_OTHER_MODE = HelperService.getString(fileLang, "player_mode.other.mode");
        PM_OTHER_INFO = HelperService.getString(fileLang, "player_mode.other.info");

        CMD_MODE_SET = HelperService.getColoredString(fileLang, "command.mode.set");
        CMD_MODE_INVALID = HelperService.getColoredString(fileLang, "command.mode.invalid");
        CMD_MODE_ERROR = HelperService.getColoredString(fileLang, "command.mode.error");

        CMD_ADD_SUCCESS = HelperService.getColoredString(fileLang, "command.add.success");
        CMD_ADD_ERROR = HelperService.getColoredString(fileLang, "command.add.error");
        CMD_ADD_NOT_ALLOWED = HelperService.getColoredString(fileLang, "command.add.not_allowed");

        CMD_REMOVE_SUCCESS = HelperService.getColoredString(fileLang, "command.remove.success");
        CMD_REMOVE_ERROR = HelperService.getColoredString(fileLang, "command.remove.error");
        CMD_REMOVE_NOT_ALLOWED = HelperService.getColoredString(fileLang, "command.remove.not_allowed");

        CMD_LIST_HEADER = HelperService.getColoredString(fileLang, "command.list.header");
        CMD_LIST_ENTRY = HelperService.getColoredString(fileLang, "command.list.entry");
        CMD_LIST_NOT_SUPPORTED = HelperService.getColoredString(fileLang, "command.list.not_supported");

        INFO_SEPARATOR = HelperService.getColoredString(fileLang, "info.separator");
        INFO_CURRENT_MODE = HelperService.getColoredString(fileLang, "info.current_mode");

        INFO_MODE_TITLE = HelperService.getColoredString(fileLang, "info.mode.title");
        INFO_MODE_DEFAULT = HelperService.getColoredString(fileLang, "info.mode.default");
        INFO_MODE_EVERYTHING = HelperService.getColoredString(fileLang, "info.mode.everything");
        INFO_MODE_WHITELIST = HelperService.getColoredString(fileLang, "info.mode.whitelist");
        INFO_MODE_BLACKLIST = HelperService.getColoredString(fileLang, "info.mode.blacklist");

        INFO_COMMANDS_TITLE = HelperService.getColoredString(fileLang, "info.commands.title");
        INFO_COMMANDS_LINE1 = HelperService.getColoredString(fileLang, "info.commands.line");
        INFO_COMMANDS_LINE2 = HelperService.getColoredString(fileLang, "info.commands.line2");
        INFO_COMMANDS_LINE3 = HelperService.getColoredString(fileLang, "info.commands.line3");

        SYS_INFO_VERSION = HelperService.getColoredString(fileLang, "system.info.version");
        SYS_INFO_UPDATES = HelperService.getColoredString(fileLang, "system.info.updates");
        SYS_INFO_DOWNLOAD = HelperService.getColoredString(fileLang, "system.info.download");

        SYS_VERSION_NEWEST = HelperService.getColoredString(fileLang, "system.version.newest");
        SYS_VERSION_OUTDATED = HelperService.getColoredString(fileLang, "system.version.outdated");
        SYS_VERSION_DISABLED = HelperService.getColoredString(fileLang, "system.version.check_disabled");
        SYS_VERSION_OLD_WARNING = HelperService.getColoredString(fileLang, "system.version.old_warning");
        SYS_VERSION_JOIN_MESSAGE = HelperService.getColoredString(fileLang, "system.version.join_message");

        SYS_ERROR_LOADING = HelperService.getColoredString(fileLang, "system.error.loading");
    }
}