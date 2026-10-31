package com.planetrealms.skyblock.leaderboard.entry;

import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.points.PlanetPoints;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Set;
import java.util.UUID;

@Getter
@NotNullByDefault
public class PlanetLeaderboardEntry extends LeaderboardEntry {
    private final Set<UUID> members;

    public PlanetLeaderboardEntry(UUID uniqueId,
                                  Set<UUID> members,
                                  double value) {
        super(uniqueId, value);
        this.members = members;
    }

    @Override
    public PlanetLeaderboardEntry withValue(double value) {
        return new PlanetLeaderboardEntry(this.getUniqueId(), this.members, value);
    }

    public static PlanetLeaderboardEntry forPlanetPoints(PlanetData entry) {
        final UUID planetId = entry.getPlanetId();
        final PlanetPoints points = entry.getPoints();

        return new PlanetLeaderboardEntry(
                planetId,
                entry.getMembersUUIDs(false),
                points.getTotalPoints()
        );
    }

    public static PlanetLeaderboardEntry forPlanetPoints(RemotePlanetData entry) {
        final UUID planetId = entry.getPlanetId();
        final PlanetPoints points = entry.getPoints();

        return new PlanetLeaderboardEntry(
                planetId,
                entry.getMembersUUIDs(false),
                points.getTotalPoints()
        );
    }

    public static PlanetLeaderboardEntry forPlanetPoints(PlanetData entry, PlanetSkillType skillType) {
        final UUID planetId = entry.getPlanetId();
        final PlanetPoints points = entry.getPoints();

        return new PlanetLeaderboardEntry(
                planetId,
                entry.getMembersUUIDs(false),
                points.getSource(skillType.getSourceType()).getTotalPoints()
        );
    }

    public static PlanetLeaderboardEntry forPlanetPoints(RemotePlanetData entry, PlanetSkillType skillType) {
        final UUID planetId = entry.getPlanetId();
        final PlanetPoints points = entry.getPoints();

        return new PlanetLeaderboardEntry(
                planetId,
                entry.getMembersUUIDs(false),
                points.getSource(skillType.getSourceType()).getTotalPoints()
        );
    }

}
