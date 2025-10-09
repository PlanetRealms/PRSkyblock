package gg.mylittleplanet.skyblock.player.tp;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.world.PlanetWorldManager;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class PlayerTeleportManager {
    private final PlanetWorldManager planetWorldManager;
    private final PlanetManager planetManager;
    private final RemotePlanetManager remotePlanetManager;
    private final RemotePlayerManager remotePlayerManager;

    public PlayerTeleportManager(@NotNull MLPSkyblock plugin) {
        this.planetWorldManager = plugin.getPlanetWorldManager();
        this.planetManager = plugin.getPlanetManager();
        this.remotePlanetManager = plugin.getRemotePlanetManager();
        this.remotePlayerManager = plugin.getRemotePlayerManager();
    }

    // FIXME add option to not ignore public planet warp!
    public @NotNull CompletableFuture<@NotNull Boolean> teleportSafely(@NotNull Player player, @NotNull LocationData locationData, boolean sendMsgs) {
        final String worldName = locationData.worldName();
            // this need to make sure that either the planet is loaded (locally or remotely)
            // or needs to preload the planet here
            if (planetWorldManager.isPlanetWorld(worldName)) {
                final UUID planetId = planetWorldManager.getPlanetOwnerId(worldName);
                if (planetManager.has(planetId)) {
                    // planet is loaded here
                    player.teleportAsync(locationData.toBukkitLocation());
                    return CompletableFuture.completedFuture(true);
                }

                final String remoteServer = remotePlanetManager.getServerByPlanetId(planetId);
                if (remoteServer != null) {
                    // need to tp to another server
                    remotePlayerManager.teleportToRemoteLocation(remoteServer, player, locationData);
                    return CompletableFuture.completedFuture(true);
                } else {
                    final Player initiator = sendMsgs ? player : null;
                    // need to load it here
                    return planetManager.resolveLocalPlanetInstanceAsync(initiator, planetId)
                            .thenApply(planetInstance -> {
                                if (planetInstance == null)
                                    return false;

                                player.teleportAsync(locationData.toBukkitLocation());
                                return true;
                            })
                            .exceptionally(ex -> {
                                ErrorLog.unexpectedError(player, "Failed to load planet " + planetId + " to teleport to", ex);
                                return null;
                            });
                }
            }

            player.teleportAsync(locationData.toBukkitLocation());
            return CompletableFuture.completedFuture(true);
    }
}
