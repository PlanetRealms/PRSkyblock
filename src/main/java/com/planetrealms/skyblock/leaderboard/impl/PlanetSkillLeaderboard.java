package com.planetrealms.skyblock.leaderboard.impl;

import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardLoadContext;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.skyblock.leaderboard.entry.PlanetLeaderboardEntry;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@RequiredArgsConstructor
@NotNullByDefault
public class PlanetSkillLeaderboard extends AbstractLeaderboard {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetSkillType skillType;

    @Override
    public String getLeaderboardName() {
        return "PLANET_" + this.skillType.name();
    }

    @Override
    protected List<PlanetLeaderboardEntry> loadAction(LeaderboardLoadContext context) {
        return context.planets().stream()
                .map(planet -> PlanetLeaderboardEntry.forPlanetPoints(planet, this.skillType))
                .toList();
    }

    @Override
    public @Nullable LeaderboardEntry getEntry(Player player) {
        final UUID planetId = INSTANCE.getPlayerManager().getPlanetIdForPlayer(player.getUniqueId());

        final RemotePlanetData remotePlanetData = this.remotePlanetManager.getPlanetDataByPlanetId(planetId, true);
        if (remotePlanetData == null) return null;

        return PlanetLeaderboardEntry.forPlanetPoints(remotePlanetData, this.skillType);
    }
}
