package com.planetrealms.skyblock.player.remote.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.economy.context.PaymentEconomyContext;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.event.RemotePlayerCurrencyModifyEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlayerCurrencyModifyEvent.class)
public class RemotePlayerCurrencyModifyListener implements SkyblockRemoteEventSubscriber<RemotePlayerCurrencyModifyEvent> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerCurrencyModifyEvent event) {
        final UUID playerId = event.getPlayerId();
        // the player should be online here for this server to receive the event
        final PRPlayer prPlayer = this.playerManager.getFromCache(playerId);
        if (prPlayer == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_DATA,
                    "Could not modify currency for player " + playerId + " because player is null in cache"
            );
            return;
        }

        final PREconomyType economyType = event.getEconomyType();
        final long value = event.getNewValue();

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
    }
}
