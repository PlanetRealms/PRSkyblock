package com.planetrealms.skyblock.player.listener.downstream;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.protocol.communication.player.connection.PlayerLoadRequest;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(PlayerLoadRequest.class)
public final class PlayerLoadRequestHandler implements RequestHandler<PlayerLoadRequest, Boolean> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public CompletableFuture<Boolean> handle(PlayerLoadRequest request) {
        final PRPlayer player = this.playerManager.get(request.getPlayerId(), true);
        if (player == null) 
            return CompletableFuture.completedFuture(false);
        
        player.setInitialJoin(request.isInitialJoin());
        this.playerManager.syncPlayerPlanetId(player);
        return CompletableFuture.completedFuture(true);
    }
}
