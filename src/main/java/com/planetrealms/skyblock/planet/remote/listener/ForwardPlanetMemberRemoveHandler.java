package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.event.ForwardPlanetMemberRemoveEvent;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(ForwardPlanetMemberRemoveEvent.class)
public class ForwardPlanetMemberRemoveHandler implements RequestHandler<ForwardPlanetMemberRemoveEvent, Boolean> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public @NotNull CompletableFuture<Boolean> handle(@NotNull ForwardPlanetMemberRemoveEvent event) {
        final boolean result = this.planetDataManager.removeMember(event.getPlanetId(), event.getPlayerId());
        return CompletableFuture.completedFuture(result);
    }
}
