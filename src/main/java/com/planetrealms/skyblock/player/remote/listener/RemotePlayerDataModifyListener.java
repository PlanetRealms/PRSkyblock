package com.planetrealms.skyblock.player.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardManager;
import com.planetrealms.skyblock.leaderboard.LeaderboardType;
import com.planetrealms.skyblock.leaderboard.custom.CustomLeaderboardType;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.skyblock.leaderboard.impl.PlayerCurrencyLeaderboard;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.skyblock.player.remote.event.RemotePlayerDataModifyEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlayerDataModifyEvent.class)
public class RemotePlayerDataModifyListener implements SkyblockRemoteEventSubscriber<RemotePlayerDataModifyEvent> {
    private final LeaderboardManager leaderboardManager = INSTANCE.getLeaderboardManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerDataModifyEvent event) {
        final UUID playerId = event.getPlayerId();

        final RemotePlayerData current = this.playerManager.getRemotePlayerData(playerId);
        final RemotePlayerData data = event.getData();

        if (current != null) {
            for (PREconomyType economyType : PREconomyType.values()) {
                final long previousBalance = current.getBalance(economyType);
                final long newBalance = data.getBalance(economyType);
                if (previousBalance != newBalance) {
                    final AbstractLeaderboard leaderboard = this.leaderboardManager.getLeaderboard(PlayerCurrencyLeaderboard.getLeaderboardFromCurrency(economyType).name());
                    leaderboard.modifyEntry(
                            LeaderboardEntry.forPlayerEconomy(current, economyType),
                            newBalance
                    );
                }
            }

            for (CustomLeaderboardType leaderboardType : INSTANCE.getCustomLeaderboardTypeManager().getValues()) {
                final String leaderboardName = leaderboardType.getLeaderboardType();

                final double previousPoints = current.getCustomLeaderboardValue(leaderboardName);
                final double newPoints = data.getCustomLeaderboardValue(leaderboardName);

                if (previousPoints != newPoints) {
                    final AbstractLeaderboard leaderboard = this.leaderboardManager.getLeaderboard(leaderboardName);
                    leaderboard.modifyEntry(
                            LeaderboardEntry.forCustomLeaderboard(current, leaderboardName),
                            newPoints
                    );
                }
            }
        }

        if (current == null || current.getTotalPlayTimeMillis() != data.getTotalPlayTimeMillis()) {
            final AbstractLeaderboard leaderboard = this.leaderboardManager.getLeaderboard(LeaderboardType.PLAYER_PLAYTIME.name());
            if (leaderboard != null)
                leaderboard.modifyEntry(LeaderboardEntry.forPlayerPlaytime(data), data.getTotalPlayTimeMillis());
        }

        if (!event.isUnloading()) {
            this.playerManager.addOnlinePlayer(event.getOriginServerId(), data);
            this.playerManager.setPlayerPlanetId(playerId, data.getPlanetId());
        }
    }
}
