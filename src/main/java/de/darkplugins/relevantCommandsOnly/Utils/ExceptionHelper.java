package de.darkplugins.relevantCommandsOnly.Utils;

import org.bukkit.Bukkit;

import static de.darkplugins.relevantCommandsOnly.Config.Savings.PCS.*;

public class ExceptionHelper {

    public static void CatchException(Exception exception) {
        throw new RuntimeException(exception);
    }

    public static void CatchException(Exception exception, String message) {
        Bukkit.getConsoleSender().sendMessage(Prefix + message);
        throw new RuntimeException(exception);
    }
}
