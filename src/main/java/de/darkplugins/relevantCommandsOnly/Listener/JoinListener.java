package de.darkplugins.relevantCommandsOnly.Listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.ArrayList;
import java.util.UUID;

import static de.darkplugins.relevantCommandsOnly.RelevantCommandsOnly.*;
import static de.darkplugins.relevantCommandsOnly.Config.Savings.PCS.*;
import static de.darkplugins.relevantCommandsOnly.Config.Savings.PLS.*;

public class JoinListener implements Listener {

    private final ArrayList<UUID> InformedPlayers;   // Local list to store informed players to not annoy them with messages
    private final Boolean UpdateAvailable;
    private final String VersionNew;

    public JoinListener(boolean updateAvailable, String versionNew) {
        this.InformedPlayers = new ArrayList<>();
        this.UpdateAvailable = updateAvailable;
        this.VersionNew = versionNew;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        UUID playerUUID = player.getUniqueId();

        // Check if updates are available & player is op
        if(UpdateAvailable && player.isOp() && !InformedPlayers.contains(playerUUID)) {
            player.sendMessage(Prefix + SYS_VERSION_JOIN_MESSAGE.replace("{version}", VersionNew));
            player.sendMessage(Prefix + SYS_INFO_DOWNLOAD.replace("{download}", SpigotDownload));
            InformedPlayers.add(playerUUID);
        }
    }
}
