package gg.mylittleplanet.skyblock.player.remote.listener;

import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.leaderboard.AbstractLeaderboard;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardManager;
import gg.mylittleplanet.skyblock.leaderboard.custom.CustomLeaderboardType;
import gg.mylittleplanet.skyblock.leaderboard.entry.LeaderboardEntry;
import gg.mylittleplanet.skyblock.leaderboard.impl.PlayerCurrencyLeaderboard;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerDataModifyEvent;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerDataModifyEvent.class)
public class RemotePlayerDataModifyListener implements SkyblockRemoteEventSubscriber<RemotePlayerDataModifyEvent> {
    private final LeaderboardManager leaderboardManager = INSTANCE.getLeaderboardManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerDataModifyEvent event) {
        final UUID playerId = event.getPlayerId();

        final RemotePlayerData current = this.playerManager.getRemotePlayerData(playerId);
        final RemotePlayerData data = event.getData();

        if (current != null) {
            for (MLPEconomyType economyType : MLPEconomyType.values()) {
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

        this.playerManager.addOnlinePlayer(event.getOriginServerId(), data);
        this.playerManager.setPlayerPlanetId(playerId, data.getPlanetId());
    }
}
