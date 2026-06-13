package com.planetrealms.skyblock.player.tp.data.impl;

import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.tp.PlayerTeleportManager;
import com.planetrealms.skyblock.player.tp.data.RemoteTeleportData;
import com.planetrealms.skyblock.player.tp.data.RemoteTeleportDataType;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class RemoteTeleportLocationData extends RemoteTeleportData<LocationData> {
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    public RemoteTeleportLocationData(@NotNull LocationData target) {
        super(RemoteTeleportDataType.LOCATION, target);
    }

    @Override
    public void handleTeleport(@NotNull PRPlayer PRPlayer) {
        final Player player = PRPlayer.getOnlinePlayer();

        this.teleportManager.teleportSafelyAsync(player, this.getTarget(), false);
    }
}
