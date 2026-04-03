package gg.mylittleplanet.skyblock.player.tp.data.impl;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.tp.data.RemoteTeleportData;
import gg.mylittleplanet.skyblock.player.tp.data.RemoteTeleportDataType;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class RemoteTeleportPlayerData extends RemoteTeleportData<UUID> {

    public RemoteTeleportPlayerData(@NotNull UUID target) {
        super(RemoteTeleportDataType.PLAYER, target);
    }

    @Override
    public void handleTeleport(@NotNull MLPPlayer mlpPlayer) {
        final Player player = mlpPlayer.getOnlinePlayer();
        final Player targetPlayer = Bukkit.getPlayer(this.getTarget());

        if (targetPlayer == null) {
            ErrorLog.unexpectedError(
                    DebugSourceImpl.PLAYER_TP,
                    "Unable to teleport player " + player.getUniqueId() + " to " + this.getTarget() + " because the target player is not online."
            );
            return;
        }

        final Location targetLocation = targetPlayer.getLocation().clone();

        // Player is online, tp them immediately
        player.teleportAsync(targetLocation);
    }
}
