package com.planetrealms.skyblock.player.tp.data.impl;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.tp.data.RemoteTeleportData;
import com.planetrealms.skyblock.player.tp.data.RemoteTeleportDataType;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@Getter
public class RemoteTeleportPlanetData extends RemoteTeleportData<UUID> {
    private final boolean warp;
    private final boolean firstJoin;

    public RemoteTeleportPlanetData(@NotNull UUID target, boolean warp) {
        this(target, warp, false);
    }

    public RemoteTeleportPlanetData(@NotNull UUID target, boolean warp, boolean firstJoin) {
        super(RemoteTeleportDataType.PLANET, target);
        this.warp = warp;
        this.firstJoin = firstJoin;
    }

    @Override
    public void handleTeleport(@NotNull PRPlayer prPlayer) {
        final Player player = prPlayer.getOnlinePlayer();
        final PlanetManager planetManager = INSTANCE.getPlanetManager();
        final PlanetInstance planet = planetManager.get(this.getTarget());

        if (planet == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_TP,
                    player,
                    "Target planet " + this.getTarget() + " is not loaded on this server for remote teleport."
            );
            INSTANCE.getPlayerTeleportManager().teleportToServerSpawn(player, ProtocolServerType.LOBBY);
            return;
        }

        if (this.firstJoin) {
            planet.getPlanetData().setFirstJoin(true);
        }

        if (warp)
            planet.warpPlayer(player);
        else
            planet.joinPlayer(player, null);
    }
}
