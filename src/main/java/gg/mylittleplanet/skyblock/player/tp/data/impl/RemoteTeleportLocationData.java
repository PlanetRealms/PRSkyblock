package gg.mylittleplanet.skyblock.player.tp.data.impl;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.skyblock.player.tp.data.RemoteTeleportData;
import gg.mylittleplanet.skyblock.player.tp.data.RemoteTeleportDataType;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class RemoteTeleportLocationData extends RemoteTeleportData<LocationData> {
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    public RemoteTeleportLocationData(@NotNull LocationData target) {
        super(RemoteTeleportDataType.LOCATION, target);
    }

    @Override
    public void handleTeleport(@NotNull MLPPlayer mlpPlayer) {
        final Player player = mlpPlayer.getOnlinePlayer();

        System.out.println("Handling teleport for " + player + " and " + this.getTarget().toBukkitLocation());
        this.teleportManager.teleportSafelyAsync(player, this.getTarget(), false);
    }
}
