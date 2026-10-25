package com.planetrealms.skyblock.leaderboard.impl;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.config.LeaderboardConfig;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.skyblock.leaderboard.entry.PlanetLeaderboardEntry;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.player.PRPlayerManager;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlanetTotalPointsLeaderboard extends AbstractLeaderboard {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public @NotNull String getLeaderboardName() {
        return "PLANET_TOTAL_POINTS";
    }

    @Override
    public void loadAction() {
        for (PlanetData planetData : INSTANCE.getPlanetDataManager().getPlanetLeaderboard()) {
            final PlanetLeaderboardEntry entry = PlanetLeaderboardEntry.forPlanetPoints(planetData);
            this.addEntry(entry);
        }
    }

    @Override
    public @Nullable LeaderboardEntry getEntry(@NotNull Player player) {
        final UUID planetId = INSTANCE.getPlayerManager().getPlanetIdForPlayer(player.getUniqueId());
        final RemotePlanetData remotePlanetData = this.remotePlanetManager.getPlanetDataByPlanetId(planetId, true);
        if (remotePlanetData == null) return null;

        return PlanetLeaderboardEntry.forPlanetPoints(remotePlanetData);
    }

    @Override
    public @NotNull List<@NotNull Component> getHologramHeader() {
        return ColorUtils.color(LeaderboardConfig.PlanetGlobal.HOLOGRAM_HEADER.get());
    }

    @Override
    public @NotNull String getHologramEntry(@NotNull LeaderboardEntry entry, int place) {
        return this.getHologramEntry(entry, place, LeaderboardConfig.PlanetGlobal.HOLOGRAM_ENTRY.get());
    }

    @Override
    public @NotNull String getHologramEntry(@NotNull LeaderboardEntry entry, int place, @Nullable String format) {
        return ColorUtils.toColoredLegacy(
                (format == null ? LeaderboardConfig.PlanetGlobal.HOLOGRAM_ENTRY.get() : format)
                        .replace("<place>", place + "")
                        .replace("<entry>", this.playerManager.getPlayerNameByIdSafe(entry.getUniqueId()))
                        .replace("<points>", (int) entry.getValue() + "")
        );
    }

    @Override
    public @NotNull String getNoHologramEntry(int place) {
        return ColorUtils.toColoredLegacy(
                LeaderboardConfig.PlanetGlobal.HOLOGRAM_NO_ENTRY.get()
                .replace("<place>", place + "")
        );
    }
}
