package com.planetrealms.skyblock.player.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardType;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.skyblock.player.remote.event.RemotePlayerPlaytimeUpdateEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlayerPlaytimeUpdateEvent.class)
public class RemotePlayerPlaytimeUpdateListener implements SkyblockRemoteEventSubscriber<RemotePlayerPlaytimeUpdateEvent> {

    @Override
    public void onEventInternal(@NotNull RemotePlayerPlaytimeUpdateEvent event) {
        final AbstractLeaderboard leaderboard = INSTANCE.getLeaderboardManager().getLeaderboard(LeaderboardType.PLAYER_PLAYTIME.name());
        if (leaderboard != null)
            leaderboard.modifyEntry(new LeaderboardEntry(event.getPlayerId(), event.getPlaytimeMillis()), event.getPlaytimeMillis());
    }
}
