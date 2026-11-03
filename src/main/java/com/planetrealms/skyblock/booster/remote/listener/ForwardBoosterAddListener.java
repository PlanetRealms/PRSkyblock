package com.planetrealms.skyblock.booster.remote.listener;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.booster.ProtocolBooster;
import com.planetrealms.skyblock.booster.remote.event.ForwardBoosterAddEvent;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.server.remote.ForwardRPCRequestSubscriber;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(ForwardBoosterAddEvent.class)
@NotNullByDefault
public class ForwardBoosterAddListener implements ForwardRPCRequestSubscriber<ForwardBoosterAddEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public CompletableFuture<RPCResponse<?>> onEventInternal(ForwardBoosterAddEvent event) {
        try {
            final ProtocolBooster booster = event.getBooster();
            final boolean success;
            switch (event.getBoosterTarget()) {
                case GLOBAL -> {
                    return INSTANCE.getBoosterManager()
                            .addGlobalBooster(event.getBooster())
                            .handle((result, error) -> {
                                if (error != null)
                                    DEBUG_LOGGER.error(
                                            DebugSourceImpl.BOOSTER,
                                            "Unable to add forwarded global booster",
                                            error
                                    );
                                return RPCResponse.forEvent(event, error == null && result);
                            });
                }
                case PLANET -> {
                    final PlanetData planet = this.planetDataManager.getFromCache(event.getTargetId());
                    if (planet == null) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLANET_DATA,
                                "Planet not loaded for booster add: " + event.getTargetId()
                        );
                        success = false;
                    } else {
                        planet.addBooster(booster);
                        success = this.planetDataManager.saveValue(planet);
                    }
                }
                case PLAYER -> {
                    final PRPlayer player = this.playerManager.getFromCache(event.getTargetId());
                    if (player == null) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLAYER_DATA,
                                "Player not loaded for booster add: " + event.getTargetId()
                        );
                        success = false;
                    } else {
                        success = player.getBoosters().add(booster);
                        if (success)
                            player.postRemoteChange();
                    }
                }
                default -> throw new IllegalArgumentException("Unknown booster target " + event.getBoosterTarget());
            }
            return CompletableFuture.completedFuture(RPCResponse.forEvent(event, success));
        } catch (Exception ex) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.BOOSTER,
                    "Unable to handle forwarded booster add for " + event.getTargetId(),
                    ex
            );
            return CompletableFuture.completedFuture(RPCResponse.forEvent(event, false));
        }
    }
}
