package gg.mylittleplanet.skyblock.player.leaderboard.hologram;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.leaderboard.PlayerLeaderboardEntry;
import gg.mylittleplanet.skyblock.player.leaderboard.PlayerLeaderboardManager;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.holoeasy.hologram.Hologram;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;

public class PlayerLeaderboardHologram extends Hologram {

    @Getter private final @NotNull PlayerHologramData hologramData;
    private final PlayerLeaderboardManager leaderboardManager = MLPSkyblock.INSTANCE.getPlayerLeaderboardManager();

    private double offset = 0.0;

    public PlayerLeaderboardHologram(@NotNull PlayerHologramData data) {
        super(MLPSkyblock.INSTANCE.getHoloEasy(), data.location());
        this.hologramData = data;
        this.displayLines();
    }

    public void displayLines() {
        final MLPEconomyType economyType = this.hologramData.economyType();
        final PlayerLeaderboardHologramLinesManager linesManager = MLPSkyblock.INSTANCE.getPlayerLeaderboardHologramManager().getLinesManager();
        for (int i = 0; i < linesManager.get(economyType).size(); i++) {
            int finalI = i;
            this.createLine(player -> linesManager.get(economyType).get(finalI));
        }

        this.createLine(player -> {
            final MLPPlayer mlpPlayer = MLPSkyblock.INSTANCE.getPlayerManager().get(player.getUniqueId());
            if (mlpPlayer == null) return "";

            final PlayerLeaderboardEntry entry = PlayerLeaderboardEntry.from(mlpPlayer, economyType);
            int ownPlace = this.leaderboardManager.getIndex(economyType, entry) + 1;
            return PlayerLeaderboardHologramLinesManager.getLeaderboardEntry(entry, ownPlace);
        });
    }

    private void createLine(@NotNull Function<Player, String> text)  {
        this.displayTextLine(text).yOffset(this.offset);
        this.offset -= 0.25;
    }
}
