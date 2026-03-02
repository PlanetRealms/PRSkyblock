package gg.mylittleplanet.skyblock.player.remote.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.economy.context.PaymentEconomyContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerCurrencyModifyEvent;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerCurrencyModifyEvent.class)
public class RemotePlayerCurrencyModifyListener implements SkyblockRemoteEventSubscriber<RemotePlayerCurrencyModifyEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerCurrencyModifyEvent event) {
        final UUID playerId = event.getPlayerId();
        // the player should be online here for this server to receive the event
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(playerId);

        final MLPEconomyType economyType = event.getEconomyType();
        final long value = event.getNewValue();

        mlpPlayer.setCurrency(economyType, value);

        if (event.getContext() instanceof PaymentEconomyContext economyContext) {
            final Player player = mlpPlayer.getOnlinePlayer();
            if (player != null) {
                       player.sendMessage(ColorUtils.color(
                        MLPMessages.PAYMENT_RECEIVED.get(),
                        Placeholder.parsed("player", this.playerManager.getPlayerNameByIdSafe(economyContext.getSourceId())),
                        Placeholder.parsed("amount", (event.getNewValue() - event.getPreviousValue()) + "")
                ));

                INSTANCE.getSounds().get("player-currency-modified").play(player);
            }
        }
    }
}
