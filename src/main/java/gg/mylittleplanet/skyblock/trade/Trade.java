package gg.mylittleplanet.skyblock.trade;

import gg.mylittleplanet.skyblock.trade.gui.PlayerTradeGUI;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Getter
@Setter
@RequiredArgsConstructor
public class Trade {
    private final @NotNull UUID tradeId;
    private final @NotNull Map<@NotNull UUID, @NotNull PlayerTrade> tradeInstances;
    private boolean completed;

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

    public void redraw() {
        this.tradeInstances.values().forEach(tradeInstance -> {
            PlayerTradeGUI inventory = tradeInstance.getTradeInventory();
            if (inventory != null)
                inventory.redraw();
        });
    }

    public @Nullable PlayerTrade getOpposingInstance(@NotNull UUID playerId) {
        return this.tradeInstances.values()
                .stream()
                .filter(instance -> !instance.getInfo().playerId().equals(playerId))
                .findFirst()
                .orElseThrow();
    }
}
