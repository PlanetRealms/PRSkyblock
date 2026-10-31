package com.planetrealms.skyblock.leaderboard.impl.playtime;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.leaderboard.LeaderboardType;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.skyblock.player.event.PRPlayerQuitEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Listener for updating the player playtime leaderboard when a player quits the server.
 */
@PRListener
public class PlayerPlaytimeLeaderboardListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    public void onPRQuit(PRPlayerQuitEvent event) {
        final var prPlayer = event.getPlayer();
        final var leaderboard = INSTANCE.getLeaderboardManager().get(LeaderboardType.PLAYER_PLAYTIME.name());
        if (leaderboard != null)
            leaderboard.modifyEntry(LeaderboardEntry.forPlayerPlaytime(prPlayer), prPlayer.getTotalPlayTimeMillis());
    }
}
