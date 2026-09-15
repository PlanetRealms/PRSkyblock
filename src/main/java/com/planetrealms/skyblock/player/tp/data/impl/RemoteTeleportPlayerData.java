package com.planetrealms.skyblock.player.tp.data.impl;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.tp.data.RemoteTeleportData;
import com.planetrealms.skyblock.player.tp.data.RemoteTeleportDataType;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

public class RemoteTeleportPlayerData extends RemoteTeleportData<UUID> {

    public RemoteTeleportPlayerData(@NotNull UUID target) {
        super(RemoteTeleportDataType.PLAYER, target);
    }

    @Override
    public void handleTeleport(@NotNull PRPlayer prPlayer) {
        final Player player = prPlayer.getOnlinePlayer();
        final Player targetPlayer = Bukkit.getPlayer(this.getTarget());

        if (targetPlayer == null) {
            DEBUG_LOGGER.error(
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
