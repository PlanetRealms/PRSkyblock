package gg.mylittleplanet.skyblock.player.tp;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.logger.DebugSource;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingImpl;
import gg.mylittleplanet.skyblock.planet.world.PlanetWorldManager;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

public class PlayerTeleportManager {
    private final PlanetWorldManager planetWorldManager;
    private final PlanetManager planetManager;
    private final RemotePlanetManager remotePlanetManager;
    private final RemotePlayerManager remotePlayerManager;
    private final MLPPlayerManager playerManager;
    private final MLPSounds sounds;

    public PlayerTeleportManager(@NotNull MLPSkyblock plugin) {
        this.planetWorldManager = plugin.getPlanetWorldManager();
        this.planetManager = plugin.getPlanetManager();
        this.remotePlanetManager = plugin.getRemotePlanetManager();
        this.remotePlayerManager = plugin.getRemotePlayerManager();
        this.playerManager = plugin.getPlayerManager();
        this.sounds = plugin.getSounds();
    }

    public @NotNull CompletableFuture<@NotNull Boolean> teleportSafelyAsync(@NotNull Player player, @NotNull LocationData locationData, boolean sendMsgs) {
        final String worldName = locationData.worldName();
        // this need to make sure that either the planet is loaded (locally or remotely)
        // or needs to preload the planet here
        if (planetWorldManager.isPlanetWorld(worldName)) {
            final UUID planetId = planetWorldManager.getPlanetOwnerId(worldName);
            final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, true);
            if (!Boolean.TRUE.equals(remotePlanetData.getSettings().getSetting(PlanetSettingImpl.PUBLIC_WARP).getValue())
                    && !remotePlanetData.getMembersUUIDs(true).contains(player.getUniqueId())
            ) {
                player.sendMessage(ColorUtils.color(
                        MLPMessages.PLANET_WARP_NOT_PUBLIC.get(),
                        Placeholder.parsed("player", playerManager.getPlayerNameByIdSafe(planetId))
                ));
                sounds.get("planet-warp-not-public").play(player);
                return CompletableFuture.completedFuture(false);
            }


            return CompletableFuture.supplyAsync(() -> {
                final AtomicBoolean teleported = new AtomicBoolean(false);
                planetManager.runActionLocalOrRemoteSync(
                        "teleport-safely-check-loaded",
                        player,
                        planetId,
                        planetInstance ->
                            player.teleportAsync(locationData.toBukkitLocation()).thenRun(() -> teleported.set(true)),
                        (server, remotePlanetData2) -> {
                            remotePlayerManager.teleportToRemoteLocation(server, player, locationData);
                            teleported.set(true);
                        },
                        () -> {
                            ErrorLog.unexpectedError(
                                    DebugSource.PLAYER_TP,
                                    player,
                                    "Failed to load planet " + planetId + " to teleport to. The planet is missing it seems."
                            );
                            teleported.set(false);
                        }
                );
                return teleported.get();
            });
        }

        player.teleportAsync(locationData.toBukkitLocation());
        return CompletableFuture.completedFuture(true);
    }
}
