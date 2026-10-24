package com.planetrealms.skyblock.player.remote.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.economy.context.PaymentEconomyContext;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.event.ForwardPlayerCurrencyModifyEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRPCRequestSubscriber;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(ForwardPlayerCurrencyModifyEvent.class)
public class ForwardPlayerCurrencyModifyListener implements SkyblockRPCRequestSubscriber<ForwardPlayerCurrencyModifyEvent> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull ForwardPlayerCurrencyModifyEvent event) {
        final UUID playerId = event.getPlayerId();
        // the player should be online here for this server to receive the event
        final PRPlayer prPlayer = this.playerManager.getFromCache(playerId);
        if (prPlayer == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_DATA,
                    String.format("Player with ID %s not found in cache for currency modify event: %s", playerId, event)
            );
            return CompletableFuture.completedFuture(RPCResponse.forEvent(event, false));
        }

        final PREconomyType economyType = event.getEconomyType();
        final long value = event.getNewValue();

        try {
            prPlayer.setCurrency(economyType, value);

            if (event.getContext() instanceof PaymentEconomyContext economyContext) {
                final Player player = prPlayer.getOnlinePlayer();
                if (player != null) {
                    player.sendMessage(ColorUtils.color(
                            PRMessages.PAYMENT_RECEIVED.get(),
                            Placeholder.parsed("player", this.playerManager.getPlayerNameByIdSafe(economyContext.getSourceId())),
                            Placeholder.parsed("amount", (event.getNewValue() - event.getPreviousValue()) + "")
                    ));

                    INSTANCE.getSounds().get("player-currency-modified").play(player);
                }
            }

            return CompletableFuture.completedFuture(RPCResponse.forEvent(event, true));
        } catch (Exception ex) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_ECONOMY,
                    "Failed to process currency modify event for player: " + playerId,
                    ex
            );
            return CompletableFuture.completedFuture(RPCResponse.forEvent(event, false));
        }
    }
}
