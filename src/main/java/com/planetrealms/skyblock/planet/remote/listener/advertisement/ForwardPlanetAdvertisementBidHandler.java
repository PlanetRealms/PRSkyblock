package com.planetrealms.skyblock.planet.remote.listener.advertisement;

import java.util.concurrent.CompletableFuture;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.planet.advertisement.bid.PlanetAdvertisementBidManager;
import com.planetrealms.skyblock.planet.remote.event.advertisement.ForwardPlanetAdvertisementBidEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(ForwardPlanetAdvertisementBidEvent.class)
public class ForwardPlanetAdvertisementBidHandler implements RequestHandler<ForwardPlanetAdvertisementBidEvent, Boolean> {

    @Override
    public CompletableFuture<Boolean> handle(ForwardPlanetAdvertisementBidEvent request) {
        try {
            this.execute(request);
            return CompletableFuture.completedFuture(true);
        } catch (Exception error) {
            return CompletableFuture.failedFuture(error);
        }
    }

    private final PlanetAdvertisementBidManager bidManager = INSTANCE.getPlanetAdvertisementBidManager();

    private void execute(@NotNull ForwardPlanetAdvertisementBidEvent event) {
        this.bidManager.placeBid(event.getPlanetId(), event.getBidIncrement());
    }
}
