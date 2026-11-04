package com.planetrealms.skyblock.booster.remote.listener;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.booster.remote.event.ForwardBoosterRemoveEvent;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(ForwardBoosterRemoveEvent.class)
@NotNullByDefault
public class ForwardBoosterRemoveHandler implements RequestHandler<ForwardBoosterRemoveEvent, Boolean> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public CompletableFuture<Boolean> handle(ForwardBoosterRemoveEvent event) {
        try {
            boolean success;
            switch (event.getBoosterTarget()) {
                case GLOBAL -> {
                    return INSTANCE.getBoosterManager()
                            .removeGlobalBooster(event.getBoosterId())
                            .handle((result, error) -> {
                                if (error != null)
                                    DEBUG_LOGGER.error(
                                            DebugSourceImpl.BOOSTER,
                                            "Unable to remove forwarded global booster",
                                            error
                                    );
                                return error == null && result;
                            });
                }
                case PLANET -> {
                    final PlanetData planet = this.planetDataManager.getFromCache(event.getTargetId());
                    if (planet == null) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLANET_DATA,
                                "Planet not loaded for booster removal: " + event.getTargetId()
                        );
                        success = false;
                    } else {
                        success = planet.getBoosters().stream()
                                .anyMatch(booster -> booster.getUuid().equals(event.getBoosterId()));
                        if (success) {
                            planet.removeBooster(event.getBoosterId());
                            success = this.planetDataManager.saveValue(planet);
                        }
                    }
                }
                case PLAYER -> {
                    final PRPlayer player = this.playerManager.getFromCache(event.getTargetId());
                    if (player == null) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLAYER_DATA,
                                "Player not loaded for booster removal: " + event.getTargetId()
                        );
                        success = false;
                    } else {
                        success = player.removeBooster(event.getBoosterId());
                    }
                }
                default -> throw new IllegalArgumentException("Unknown booster target " + event.getBoosterTarget());
            }
            return CompletableFuture.completedFuture(success);
        } catch (Exception ex) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.BOOSTER,
                    "Unable to handle forwarded booster removal for " + event.getTargetId(),
                    ex
            );
            return CompletableFuture.completedFuture(false);
        }
    }
}
