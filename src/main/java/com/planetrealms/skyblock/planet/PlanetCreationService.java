package com.planetrealms.skyblock.planet;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.server.ProtocolServerData;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public final class PlanetCreationService {
    private static final Set<UUID> CREATING_PLAYERS = ConcurrentHashMap.newKeySet();

    private PlanetCreationService() {
    }

    public static void createAndJoin(@NotNull Player player, @NotNull String template) {
        final UUID playerId = player.getUniqueId();
        if (!CREATING_PLAYERS.add(playerId)) return;

        INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, ctx -> {
            try {
                if (INSTANCE.getPlanetDataManager().get(playerId, false) != null) {
                    runForOnlinePlayer(player, () -> {
                        player.sendMessage(ColorUtils.color(PRMessages.PLANET_ALREADY_EXISTS.get()));
                        INSTANCE.getSounds().get("planet-already-exists").play(player);
                    });
                    CREATING_PLAYERS.remove(playerId);
                    return;
                }

                if (!INSTANCE.getServerType().isHostMode()) {
                    final Optional<ProtocolServerData> server = INSTANCE.getRemoteServerManager().findHostModeServer(false);
                    if (server.isEmpty()) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.SERVER_CONNECTION,
                                player,
                                "Unable to find an available server for creating a planet."
                        );
                        CREATING_PLAYERS.remove(playerId);
                        return;
                    }

                    final String serverId = server.get().serverId();
                    INSTANCE.getForwardPlanetManager().forwardPlanetCreate(playerId, serverId, template)
                            .thenAccept(planetData -> {
                                if (planetData == null) {
                                    DEBUG_LOGGER.error(
                                            DebugSourceImpl.PLANET_INSTANCE,
                                            player,
                                            "Failed to create planet for player " + playerId
                                    );
                                    return;
                                }

                                runForOnlinePlayer(player, () -> {
                                    final PRPlayer prPlayer = INSTANCE.getPlayerManager().getFromCache(playerId);
                                    if (prPlayer != null)
                                        INSTANCE.getRemotePlanetManager().joinRemotePlanet(prPlayer, serverId, planetData.getPlanetId(), null);
                                });
                            })
                            .whenComplete((ignored, error) -> {
                                CREATING_PLAYERS.remove(playerId);
                                if (error != null)
                                    DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, player, "Failed to create planet", error);
                            });
                    return;
                }

                INSTANCE.getPlanetManager().createNewPlanetInstanceAsync(new PlanetData(playerId, template))
                        .thenAccept(planet -> {
                            if (planet == null) {
                                DEBUG_LOGGER.error(
                                        DebugSourceImpl.PLANET_INSTANCE,
                                        player,
                                        "Failed to create planet for player " + playerId
                                );
                                return;
                            }

                            runForOnlinePlayer(player, () -> {
                                player.sendMessage(ColorUtils.color(PRMessages.PLANET_CREATION_SUCCESS.get()));
                                INSTANCE.getSounds().get("planet-creation-success").play(player);
                                planet.joinPlayer(player, null);
                            });
                        })
                        .whenComplete((ignored, error) -> {
                            CREATING_PLAYERS.remove(playerId);
                            if (error != null)
                                DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, player, "Failed to create planet", error);
                        });
            } catch (Exception exception) {
                CREATING_PLAYERS.remove(playerId);
                DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, player, "Failed to create planet", exception);
            }
        }));
    }

    private static void runForOnlinePlayer(@NotNull Player player, @NotNull Runnable action) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            if (player.isOnline())
                action.run();
        }));
    }
}
