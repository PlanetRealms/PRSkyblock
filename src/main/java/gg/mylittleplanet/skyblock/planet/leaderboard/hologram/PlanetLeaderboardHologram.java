package gg.mylittleplanet.skyblock.planet.leaderboard.hologram;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.leaderboard.PlanetLeaderboardEntry;
import gg.mylittleplanet.skyblock.planet.leaderboard.PlanetLeaderboardManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.holoeasy.hologram.Hologram;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;

public class PlanetLeaderboardHologram extends Hologram {

    private final PlanetLeaderboardManager leaderboardManager = MLPSkyblock.INSTANCE.getPlanetLeaderboardManager();
    private final PlanetManager planetManager = MLPSkyblock.INSTANCE.getPlanetManager();
    private final RemotePlanetManager remotePlanetManager = MLPSkyblock.INSTANCE.getRemotePlanetManager();
    private final PlanetDataManager planetDataManager = MLPSkyblock.INSTANCE.getPlanetDataManager();

    private double offset = 0.0;

    public PlanetLeaderboardHologram(@NotNull Location location) {
        super(MLPSkyblock.INSTANCE.getHoloEasy(), location);
        this.displayLines();
    }

    public void displayLines() {
        final PlanetLeaderboardHologramLinesManager linesManager = MLPSkyblock.INSTANCE.getPlanetLeaderboardHologramManager().getLinesManager();
        for (int i = 0; i < linesManager.getSet().size(); i++) {
            int finalI = i;
            this.createLine(player -> linesManager.getSet().get(finalI));
        }

        this.createLine(player -> {
            final MLPPlayer mlpPlayer = MLPSkyblock.INSTANCE.getPlayerManager().get(player.getUniqueId());
            if (mlpPlayer == null) return "";

            final UUID planetId = this.planetManager.getPlanetIdForPlayer(mlpPlayer);
            final String targetServer = this.remotePlanetManager.getServerByPlanetId(planetId);

            RemotePlanetData remotePlanetData;
            if (targetServer != null)
                remotePlanetData = this.remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
            else {
                final PlanetData planetData = this.planetDataManager.get(planetId);
                if (planetData != null)
                    remotePlanetData = RemotePlanetData.of(planetData);
                else
                    remotePlanetData = null;
            }

            if (remotePlanetData == null) return "";

            final PlanetLeaderboardEntry entry = PlanetLeaderboardEntry.from(remotePlanetData);
            int ownPlace = this.leaderboardManager.getIndex(entry) + 1;
            return PlanetLeaderboardHologramLinesManager.getLeaderboardEntry(entry, ownPlace);
        });
    }

    private void createLine(@NotNull Function<Player, String> text)  {
        this.displayTextLine(text).yOffset(this.offset);
        this.offset -= 0.25;
    }
}
