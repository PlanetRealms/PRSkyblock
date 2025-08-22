package gg.mylittleplanet.skyblock.player.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerCurrencyModifyEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(eventType = RemotePlayerCurrencyModifyEvent.class)
public class RemotePlayerCurrencyModifyListener implements EventSubscriber<RemotePlayerCurrencyModifyEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEvent(@NotNull RemotePlayerCurrencyModifyEvent event) {
        final UUID playerId = event.getPlayerId();
        final MLPPlayer player = this.playerManager.get(playerId);
        if (player == null) return;

        final MLPEconomyType economyType = event.getEconomyType();
        switch (economyType) {
            case MONEY -> player.setMoney(event.getValue());
            case EXP -> player.setExp(event.getValue());
            case STARS -> player.setStars(event.getValue());
        }
    }
}
