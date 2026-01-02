package gg.mylittleplanet.skyblock.player.tp.data.impl;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.tp.data.RemoteTeleportData;
import gg.mylittleplanet.skyblock.player.tp.data.RemoteTeleportDataType;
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

        if (targetPlayer == null) return; // TODO add debug statement in case this teleport fails

        final Location targetLocation = targetPlayer.getLocation().clone();

        // Player is online, tp them immediately
        player.teleportAsync(targetLocation);
    }
}
