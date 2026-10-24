package com.planetrealms.skyblock.test.listeners;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCEventSubscriber;
import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.testevents.backend.impl.GetPlayerSnapshotEvent;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public final class GetPlayerSnapshotTestListener implements RPCEventSubscriber<GetPlayerSnapshotEvent> {

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEvent(@NotNull GetPlayerSnapshotEvent event) {
        final CompletableFuture<RPCResponse<?>> response = new CompletableFuture<>();
        final Runnable capture = () -> {
            try {
                response.complete(RPCResponse.forEvent(event, PlayerSnapshotFactory.capture(event.getPlayerName())));
            } catch (Exception exception) {
                response.completeExceptionally(exception);
            }
        };
        if (Bukkit.isPrimaryThread()) capture.run();
        else Bukkit.getScheduler().runTask(PRSkyblock.INSTANCE, capture);
        return response;
    }
}
