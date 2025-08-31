package gg.mylittleplanet.skyblock.leaderboard.impl;

import gg.mylittleplanet.skyblock.leaderboard.AbstractLeaderboard;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardEntry;
import gg.mylittleplanet.skyblock.leaderboard.config.LeaderboardConfig;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetTotalPointsLeaderboard extends AbstractLeaderboard {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public @NotNull List<@NotNull LeaderboardEntry> loadAction() {
        final List<LeaderboardEntry> entries = new ArrayList<>();
        for (PlanetData planetData : INSTANCE.getPlanetDataManager().getPlanetLeaderboard()) {
            final LeaderboardEntry entry = LeaderboardEntry.forPlanetPoints(planetData);
            entries.add(entry);
        }

        return entries;
    }

    @Override
    public @Nullable LeaderboardEntry getEntry(@NotNull Player player) {
        final UUID planetId = INSTANCE.getPlayerManager().getPlanetIdForPlayer(player.getUniqueId());
        final String targetServer = this.remotePlanetManager.getServerByPlanetId(planetId);

        RemotePlanetData remotePlanetData;
        if (targetServer != null)
            remotePlanetData = this.remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
        else {
            final PlanetData planetData = this.planetDataManager.get(planetId, false);
            if (planetData != null)
                remotePlanetData = RemotePlanetData.of(planetData);
            else
                remotePlanetData = null;
        }

        if (remotePlanetData == null) return null;

        return LeaderboardEntry.forPlanetPoints(remotePlanetData);
    }

    @Override
    public @NotNull List<@NotNull Component> getHologramHeader() {
        return ColorUtils.color(LeaderboardConfig.PlanetGlobal.HOLOGRAM_HEADER.getValue());
    }

    @Override
    public @NotNull String getHologramEntry(@NotNull LeaderboardEntry entry, int place) {
        return ColorUtils.toColoredLegacy(
                LeaderboardConfig.PlanetGlobal.HOLOGRAM_ENTRY.getValue()
                .replace("<place>", place + "")
                .replace("<entry>", entry.name())
                .replace("<points>", entry.value() + "")
        );
    }

    @Override
    public @NotNull String getNoHologramEntry(int place) {
        return ColorUtils.toColoredLegacy(
                LeaderboardConfig.PlanetGlobal.HOLOGRAM_NO_ENTRY.getValue()
                .replace("<place>", place + "")
        );
    }
}
