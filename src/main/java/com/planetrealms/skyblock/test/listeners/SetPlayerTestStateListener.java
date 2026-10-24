package com.planetrealms.skyblock.test.listeners;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCEventSubscriber;
import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.testevents.backend.impl.SetPlayerTestStateEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

/** Enabled only in explicitly configured test environments. */
public final class SetPlayerTestStateListener implements RPCEventSubscriber<SetPlayerTestStateEvent> {

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEvent(@NotNull SetPlayerTestStateEvent event) {
        final CompletableFuture<RPCResponse<?>> response = new CompletableFuture<>();
        final Runnable apply = () -> {
            try {
                final Player player = PlayerSnapshotFactory.findPlayer(event.getPlayerName());
                if (player != null) {
                    final var data = PlayerSnapshotFactory.getData(player);
                    if (data != null) {
                        if (event.getMoney() != null) {
                            if (event.getMoney() < 0)
                                throw new IllegalArgumentException("Test balance cannot be negative");
                            data.setCurrency(PREconomyType.MONEY, event.getMoney());
                        }
                        if (event.getPaymentsEnabled() != null)
                            data.setPaymentsEnabled(event.getPaymentsEnabled());
                        if (event.getFoodLevel() != null)
                            player.setFoodLevel(Math.clamp(event.getFoodLevel(), 0, 20));
                        if (event.getHealth() != null)
                            player.setHealth(Math.clamp(event.getHealth(), 0,
                                    player.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue()));
                    }
                }
                response.complete(RPCResponse.forEvent(event, PlayerSnapshotFactory.capture(event.getPlayerName())));
            } catch (Exception exception) {
                response.completeExceptionally(exception);
            }
        };
        if (Bukkit.isPrimaryThread()) apply.run();
        else Bukkit.getScheduler().runTask(PRSkyblock.INSTANCE, apply);
        return response;
    }
}
