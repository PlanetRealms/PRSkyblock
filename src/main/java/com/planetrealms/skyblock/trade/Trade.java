package com.planetrealms.skyblock.trade;

import com.planetrealms.skyblock.trade.gui.PlayerTradeGUI;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * This is the shared trade instance, which contains
 * the player-specific views of every person involved in the trade.
 */
@Getter
@Setter
@RequiredArgsConstructor
public class Trade {
    private final @NotNull UUID tradeId;
    private final @NotNull Map<@NotNull UUID, @NotNull PlayerTrade> tradeInstances;
    private boolean completed;
    private long revision;

    public boolean hasMutualAccept() {
        return this.tradeInstances.values()
                .stream()
                .allMatch(PlayerTrade::isAccepted);
    }

    public boolean isSameServerTrade() {
        return this.tradeInstances.values()
                .stream()
                .map(instance -> instance.getInfo().playerServer())
                .distinct()
                .count() <= 1;
    }

    /**
     * Get the remote server of this trade.
     * @return Remote server, null if it's a same server trade
     */
    public @Nullable String getRemoteServer() {
        return this.tradeInstances.values()
                .stream()
                .filter(instance -> !instance.getInfo().playerServer().equals(INSTANCE.getServerId()))
                .findFirst()
                .map(trade -> trade.getInfo().playerServer())
                .orElse(null);
    }

    public @Nullable PlayerTrade getPlayerInstance(@NotNull UUID playerId) {
        return this.tradeInstances.values()
                .stream()
                .filter(anotherInstance -> anotherInstance.getInfo().playerId().equals(playerId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Redraw all trade inventory instances that are available in this local server.
     */
    public void redraw() {
        this.tradeInstances.values().forEach(tradeInstance -> {
            final PlayerTradeGUI inventory = tradeInstance.getTradeInventory();
            if (inventory != null)
                inventory.redraw();
        });
    }

    /**
     * Gets the opposing side of this trade.
     * @param playerId Player ID involved in this trade
     * @return Opposing player trade view, null if invalid UUID
     */
    public @Nullable PlayerTrade getOpposingInstance(@NotNull UUID playerId) {
        return this.tradeInstances.values()
                .stream()
                .filter(instance -> !instance.getInfo().playerId().equals(playerId))
                .findFirst()
                .orElseThrow();
    }
}
