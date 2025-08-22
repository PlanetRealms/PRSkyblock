package gg.mylittleplanet.skyblock.player.leaderboard;

import com.google.common.collect.ListMultimap;
import com.google.common.collect.MultimapBuilder;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class PlayerLeaderboardManager {

    private final ListMultimap<MLPEconomyType, PlayerLeaderboardEntry> leaderboards = MultimapBuilder.enumKeys(MLPEconomyType.class)
            .arrayListValues()
            .build();

    public void loadAction() {
        for (MLPEconomyType economyType : MLPEconomyType.values()) {
            final Set<PlayerLeaderboardEntry> entries = new HashSet<>();
            for (MLPPlayer player : MLPSkyblock.INSTANCE.getPlayerManager().getPlayerLeaderboard(economyType)) {
                final PlayerLeaderboardEntry entry = PlayerLeaderboardEntry.from(player, economyType);
                entries.add(entry);
            }

            this.leaderboards.putAll(economyType, entries);
        }
    }

    public void modifyEntry(@NotNull MLPEconomyType economyType, @NotNull RemotePlayerData player) {
        final List<PlayerLeaderboardEntry> entries = this.leaderboards.get(economyType);
        entries.removeIf(entry -> entry.playerId().equals(player.getPlayerId()));

        final @NotNull PlayerLeaderboardEntry newEntry = PlayerLeaderboardEntry.from(player, economyType);
        int index = Collections.binarySearch(entries, newEntry, Comparator.reverseOrder());
        if (index < 0)
            index = -(index + 1); // Calculate insertion point


        entries.add(index, newEntry);
    }

    public int getIndex(@NotNull MLPEconomyType economyType, @NotNull PlayerLeaderboardEntry entry) {
        final List<PlayerLeaderboardEntry> entries = this.leaderboards.get(economyType);
        return Collections.binarySearch(entries, entry, Comparator.reverseOrder());
    }

    public @NotNull List<@NotNull PlayerLeaderboardEntry> getLeaderboard(@NotNull MLPEconomyType economyType) {
        return this.leaderboards.get(economyType);
    }
}
