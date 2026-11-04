package com.planetrealms.skyblock.booster.remote.listener;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.server.remote.ForwardRequestExecution;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.booster.ProtocolBooster;
import com.planetrealms.skyblock.booster.remote.event.ForwardBoosterAddEvent;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(ForwardBoosterAddEvent.class)
@NotNullByDefault
public class ForwardBoosterAddHandler implements RequestHandler<ForwardBoosterAddEvent, Boolean> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public CompletableFuture<Boolean> handle(ForwardBoosterAddEvent event) {
        final ProtocolBooster booster = event.getBooster();
        return switch (event.getBoosterTarget()) {
            case GLOBAL -> INSTANCE.getBoosterManager()
                    .addGlobalBooster(booster)
                    .exceptionally(error -> {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.BOOSTER,
                                "Unable to add forwarded global booster",
                                error
                        );
                        return false;
                    });
            case PLANET -> ForwardRequestExecution.onMainThread(() -> {
                        final PlanetData planet = this.planetDataManager.getFromCache(event.getTargetId());
                        if (planet == null) {
                            DEBUG_LOGGER.error(
                                    DebugSourceImpl.PLANET_DATA,
                                    "Planet not loaded for booster add: " + event.getTargetId()
                            );
                            return null;
                        }
                        planet.addBooster(booster);
                        return planet;
                    })
                    .thenCompose(planet -> planet == null
                            ? CompletableFuture.completedFuture(false)
                            : CompletableFuture.supplyAsync(() -> this.planetDataManager.saveValue(planet))
                    )
                    .exceptionally(error -> {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.BOOSTER,
                                "Unable to handle forwarded planet booster add for " + event.getTargetId(),
                                error
                        );
                        return false;
                    });
            case PLAYER -> ForwardRequestExecution.onMainThread(() -> {
                        final PRPlayer player = this.playerManager.getFromCache(event.getTargetId());
                        if (player == null) {
                            DEBUG_LOGGER.error(
                                    DebugSourceImpl.PLAYER_DATA,
                                    "Player not loaded for booster add: " + event.getTargetId()
                            );
                            return false;
                        }
                        return player.addBooster(booster);
                    })
                    .exceptionally(error -> {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.BOOSTER,
                                "Unable to handle forwarded player booster add for " + event.getTargetId(),
                                error
                        );
                        return false;
                    });
        };
    }
}
