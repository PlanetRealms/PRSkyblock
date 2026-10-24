package com.planetrealms.skyblock.player.remote.listener;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.event.ForwardPlayerVariableModifyEvent;
import com.planetrealms.skyblock.player.variable.PlayerVariablesConfig;
import com.planetrealms.skyblock.server.remote.SkyblockRPCRequestSubscriber;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(ForwardPlayerVariableModifyEvent.class)
public class ForwardPlayerVariableModifyListener implements SkyblockRPCRequestSubscriber<ForwardPlayerVariableModifyEvent> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull ForwardPlayerVariableModifyEvent event) {
        if (!PlayerVariablesConfig.isDefined(event.getKey()))
            return CompletableFuture.completedFuture(RPCResponse.forEvent(event, false));

        // The data must be owned by this server, not loaded as a second MongoDB copy.
        final PRPlayer player = this.playerManager.getFromCache(event.getPlayerId());
        if (player == null || Bukkit.getPlayer(event.getPlayerId()) == null)
            return CompletableFuture.completedFuture(RPCResponse.forEvent(event, false));

        if (event.getValue() == null) 
            player.removePlayerVariable(event.getKey());
        else 
            player.setPlayerVariable(event.getKey(), event.getValue());

        return CompletableFuture.completedFuture(RPCResponse.forEvent(event, true));
    }
}
