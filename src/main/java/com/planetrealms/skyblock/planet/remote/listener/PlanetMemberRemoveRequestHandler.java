package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.communication.PlanetMemberRemoveRequest;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(PlanetMemberRemoveRequest.class)
public class PlanetMemberRemoveRequestHandler implements RequestHandler<PlanetMemberRemoveRequest, Boolean> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public @NotNull CompletableFuture<Boolean> handle(@NotNull PlanetMemberRemoveRequest event) {
        final boolean result = this.planetDataManager.removeMember(event.getPlanetId(), event.getPlayerId());
        return CompletableFuture.completedFuture(result);
    }
}
