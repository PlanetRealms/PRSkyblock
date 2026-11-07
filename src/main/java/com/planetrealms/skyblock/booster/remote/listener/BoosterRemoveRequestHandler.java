package com.planetrealms.skyblock.booster.remote.listener;

import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.booster.remote.communication.BoosterRemoveRequest;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(BoosterRemoveRequest.class)
@NotNullByDefault
public class BoosterRemoveRequestHandler implements RequestHandler<BoosterRemoveRequest, Boolean> {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public CompletableFuture<Boolean> handle(BoosterRemoveRequest event) {
        return switch (event.getBoosterTarget()) {
            case GLOBAL -> INSTANCE.getBoosterManager()
                    .removeGlobalBooster(event.getBoosterId())
                    .exceptionally(error -> {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.BOOSTER,
                                "Unable to remove forwarded global booster",
                                error
                        );
                        return false;
                    });
            case PLANET -> taskScheduler.supplySync(INSTANCE, () -> {
                        final PlanetData planet = this.planetDataManager.getFromCache(event.getTargetId());
                        if (planet == null) {
                            DEBUG_LOGGER.error(
                                    DebugSourceImpl.PLANET_DATA,
                                    "Planet not loaded for booster removal: " + event.getTargetId()
                            );
                            return null;
                        }
                        final boolean hasBooster = planet.getBoosters().stream()
                                .anyMatch(booster -> booster.getUuid().equals(event.getBoosterId()));
                        if (!hasBooster) {
                            return null;
                        }
                        planet.removeBooster(event.getBoosterId());
                        return planet;
                    })
                    .thenCompose(planet -> planet == null
                            ? CompletableFuture.completedFuture(false)
                            : CompletableFuture.supplyAsync(() -> this.planetDataManager.saveValue(planet))
                    )
                    .exceptionally(error -> {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.BOOSTER,
                                "Unable to handle forwarded planet booster removal for " + event.getTargetId(),
                                error
                        );
                        return false;
                    });
            case PLAYER -> taskScheduler.supplySync(INSTANCE, () -> {
                        final PRPlayer player = this.playerManager.getFromCache(event.getTargetId());
                        if (player == null) {
                            DEBUG_LOGGER.error(
                                    DebugSourceImpl.PLAYER_DATA,
                                    "Player not loaded for booster removal: " + event.getTargetId()
                            );
                            return false;
                        }
                        return player.removeBooster(event.getBoosterId());
                    })
                    .exceptionally(error -> {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.BOOSTER,
                                "Unable to handle forwarded player booster removal for " + event.getTargetId(),
                                error
                        );
                        return false;
                    });
        };
    }
}
