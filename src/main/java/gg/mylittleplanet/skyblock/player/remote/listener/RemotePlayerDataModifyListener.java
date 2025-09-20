package gg.mylittleplanet.skyblock.player.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardEntry;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardManager;
import gg.mylittleplanet.skyblock.leaderboard.impl.PlayerCurrencyLeaderboard;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerDataModifyEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerDataModifyEvent.class)
public class RemotePlayerDataModifyListener implements EventSubscriber<RemotePlayerDataModifyEvent> {
    private final LeaderboardManager leaderboardManager = INSTANCE.getLeaderboardManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEvent(@NotNull RemotePlayerDataModifyEvent event) {
        final UUID playerId = event.getPlayerId();

        final RemotePlayerData current = this.playerManager.getRemotePlayerData(playerId);
        final RemotePlayerData data = event.getData();

        if (current != null)
            for (MLPEconomyType economyType : MLPEconomyType.values()) {
                final long previousBalance = current.getBalance(economyType);
                final long newBalance = data.getBalance(economyType);
                if (previousBalance != newBalance)
                    this.leaderboardManager.modifyEntry(
                            PlayerCurrencyLeaderboard.getLeaderboardFromCurrency(economyType),
                            LeaderboardEntry.forPlayerEconomy(current, economyType),
                            newBalance
                    );
            }

        this.playerManager.addOnlinePlayer(event.getInstanceId(), data);
        this.playerManager.setPlayerPlanetId(playerId, data.getPlanetId());
    }
}
