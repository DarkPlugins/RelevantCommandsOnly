package de.darkplugins.relevantCommandsOnly.Utils;

import de.darkplugins.relevantCommandsOnly.Models.PlayerMode;
import de.darkplugins.relevantCommandsOnly.RelevantCommandsOnly;
import java.sql.*;
import java.util.*;

public class DBService {
    private static String DBUrl;

    public DBService(RelevantCommandsOnly plugin) throws Exception {
        DBUrl = "jdbc:sqlite:" + plugin.getDataFolder() + "data.db";
        if(!EnsureDBStorage()) {
            throw new Exception("Database connection failed");
        }
    }

    // --- EnsureDBStorage ---
    private synchronized boolean EnsureDBStorage() {
        try (Connection conn = DriverManager.getConnection(DBUrl)) {
            if (conn != null) {
                // Erstelle Tabellen
                try (Statement stmt = conn.createStatement()) {
                    // Player Mode Tabelle
                    stmt.execute("""
                        CREATE TABLE IF NOT EXISTS PlayerMode (
                            uuid TEXT PRIMARY KEY,
                            mode TEXT NOT NULL
                        );
                    """);

                    // Commands Tabelle
                    stmt.execute("""
                        CREATE TABLE IF NOT EXISTS PlayerCommand (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            player_uuid TEXT NOT NULL,
                            mode TEXT NOT NULL,
                            command TEXT NOT NULL,
                            UNIQUE(player_uuid, mode, command),
                            FOREIGN KEY(player_uuid) REFERENCES PlayerMode(uuid)
                        );
                    """);
                }
                return true;
            }
        } catch (SQLException exception) {
            ExceptionHelper.CatchException(exception);
        }
        return false;
    }

    // --- GetPlayerMode ---
    public static String GetPlayerMode(UUID playerUUID) {
        try (Connection conn = DriverManager.getConnection(DBUrl);
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT mode FROM PlayerMode WHERE uuid = ?")) {
            ps.setString(1, String.valueOf(playerUUID));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("mode");
            }
        } catch (SQLException exception) {
            ExceptionHelper.CatchException(exception);
        }
        return PlayerMode.DEFAULT;
    }

    // --- SetPlayerMode ---
    public static boolean SetPlayerMode(UUID playerUUID, String mode) {
        // Validierung: Nur bekannte Modi erlaubt
        if (!mode.equalsIgnoreCase(PlayerMode.DEFAULT) &&
                !mode.equalsIgnoreCase(PlayerMode.EVERYTHING) &&
                !mode.equalsIgnoreCase(PlayerMode.BLACKLIST) &&
                !mode.equalsIgnoreCase(PlayerMode.WHITELIST)) {
            mode = PlayerMode.DEFAULT; // Fallback auf DEFAULT
        }

        try (Connection conn = DriverManager.getConnection(DBUrl);
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO PlayerMode(uuid, mode) VALUES (?, ?) " +
                             "ON CONFLICT(uuid) DO UPDATE SET mode = excluded.mode")) {
            ps.setString(1, String.valueOf(playerUUID));
            ps.setString(2, mode);
            ps.executeUpdate();
            return true;
        } catch (SQLException exception) {
            ExceptionHelper.CatchException(exception);
        }
        return false;
    }

    // --- SetPlayerCommand ---
    public static boolean SetPlayerCommand(UUID playerUUID, String mode, String command) {
        try (Connection conn = DriverManager.getConnection(DBUrl)) {
            conn.setAutoCommit(false);

            // Mode in PlayerMode Tabelle eintragen, falls nicht, existiert
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT OR IGNORE INTO PlayerMode(uuid, mode) VALUES (?, ?)")) {
                ps.setString(1, String.valueOf(playerUUID));
                ps.setString(2, mode);
                ps.executeUpdate();
            }

            // Command einfügen
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT OR IGNORE INTO PlayerCommand(player_uuid, mode, command) VALUES (?, ?, ?)")) {
                ps.setString(1, String.valueOf(playerUUID));
                ps.setString(2, mode);
                ps.setString(3, command);
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException exception) {
            ExceptionHelper.CatchException(exception);
        }
        return false;
    }

    // --- RemovePlayerCommand ---
    public static boolean RemovePlayerCommand(UUID playerUUID, String mode, String command) {
        try (Connection conn = DriverManager.getConnection(DBUrl);
             PreparedStatement ps = conn.prepareStatement(
                     "DELETE FROM PlayerCommand WHERE player_uuid = ? AND mode = ? AND command = ?")) {
            ps.setString(1, String.valueOf(playerUUID));
            ps.setString(2, mode);
            ps.setString(3, command);
            int affected = ps.executeUpdate();
            return affected > 0;
        } catch (SQLException exception) {
            ExceptionHelper.CatchException(exception);
        }
        return false;
    }

    // --- GetPlayerCommands ---
    public static List<String> GetPlayerCommands(UUID playerUUID, String mode) {
        List<String> commands = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DBUrl);
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT command FROM PlayerCommand WHERE player_uuid = ? AND mode = ?")) {
            ps.setString(1, String.valueOf(playerUUID));
            ps.setString(2, mode);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                commands.add(rs.getString("command"));
            }
        } catch (SQLException exception) {
            ExceptionHelper.CatchException(exception);
        }
        return commands;
    }
}