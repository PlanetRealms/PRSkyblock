package com.planetrealms.skyblock.leaderboard.entry;

import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.points.PlanetPoints;
import com.planetrealms.skyblock.planet.remote.points.RemotePlanetPoints;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Getter
@NotNullByDefault
public class PlanetLeaderboardEntry extends LeaderboardEntry {
    @Unmodifiable
    private final Set<UUID> members;
    @Unmodifiable
    private final Map<UUID, Float> contributions;

    public PlanetLeaderboardEntry(UUID uniqueId,
                                  Set<UUID> members,
                                  double value,
                                  Map<UUID, Float> contributions) {
        super(uniqueId, value);
        this.members = members;
        this.contributions = contributions;
    }

    public static PlanetLeaderboardEntry forPlanetPoints(PlanetData entry) {
        return create(entry.getPlanetId(), entry.getMembersUUIDs(true), entry.getPoints(), null);
    }

    public static PlanetLeaderboardEntry forPlanetPoints(RemotePlanetData entry) {
        return create(entry.getPlanetId(), entry.getMembersUUIDs(true), entry.getPoints(), null);
    }

    public static PlanetLeaderboardEntry forPlanetPoints(PlanetData entry, PlanetSkillType skillType) {
        return create(entry.getPlanetId(), entry.getMembersUUIDs(true), entry.getPoints(), skillType);
    }

    public static PlanetLeaderboardEntry forPlanetPoints(RemotePlanetData entry, PlanetSkillType skillType) {
        return create(entry.getPlanetId(), entry.getMembersUUIDs(true), entry.getPoints(), skillType);
    }

    private static PlanetLeaderboardEntry create(UUID planetId, Set<UUID> members, RemotePlanetPoints points, @Nullable PlanetSkillType skillType) {
        final double value = skillType == null
                ? points.getTotalPoints()
                : points.getSource(skillType.getSourceType()).getTotalPoints();
        return new PlanetLeaderboardEntry(
                planetId,
                members,
                value,
                points.getPlayerContributions(members, skillType)
        );
    }

    private static PlanetLeaderboardEntry create(UUID planetId, Set<UUID> members, PlanetPoints points, @Nullable PlanetSkillType skillType) {
        final double value = skillType == null
                ? points.getTotalPoints()
                : points.getSource(skillType.getSourceType()).getTotalPoints();

        return new PlanetLeaderboardEntry(
                planetId,
                members,
                value,
                points.getPlayerContributions(members, skillType)
        );
    }
}
