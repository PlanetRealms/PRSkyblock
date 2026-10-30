package com.planetrealms.skyblock.leaderboard.entry;

import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.points.PlanetPoints;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

@Getter
public class PlanetLeaderboardEntry extends LeaderboardEntry {
    private final @NotNull Set<@NotNull UUID> members;

    public PlanetLeaderboardEntry(@NotNull UUID uniqueId,
                                  @NotNull Set<@NotNull UUID> members,
                                  double value) {
        super(uniqueId, value);
        this.members = members;
    }

    @Override
    public @NotNull PlanetLeaderboardEntry withValue(double value) {
        return new PlanetLeaderboardEntry(this.getUniqueId(), this.members, value);
    }

    public static @NotNull PlanetLeaderboardEntry forPlanetPoints(@NotNull PlanetData entry) {
        final UUID planetId = entry.getPlanetId();
        final PlanetPoints points = entry.getPoints();

        return new PlanetLeaderboardEntry(
                planetId,
                entry.getMembersUUIDs(false),
                points.getTotalPoints()
        );
    }

    public static @NotNull PlanetLeaderboardEntry forPlanetPoints(@NotNull RemotePlanetData entry) {
        final UUID planetId = entry.getPlanetId();
        final PlanetPoints points = entry.getPoints();

        return new PlanetLeaderboardEntry(
                planetId,
                entry.getMembersUUIDs(false),
                points.getTotalPoints()
        );
    }

    public static @NotNull PlanetLeaderboardEntry forPlanetPoints(@NotNull PlanetData entry, @NotNull PlanetSkillType skillType) {
        final UUID planetId = entry.getPlanetId();
        final PlanetPoints points = entry.getPoints();

        return new PlanetLeaderboardEntry(
                planetId,
                entry.getMembersUUIDs(false),
                points.getSource(skillType.getSourceType()).getTotalPoints()
        );
    }

    public static @NotNull PlanetLeaderboardEntry forPlanetPoints(@NotNull RemotePlanetData entry, @NotNull PlanetSkillType skillType) {
        final UUID planetId = entry.getPlanetId();
        final PlanetPoints points = entry.getPoints();

        return new PlanetLeaderboardEntry(
                planetId,
                entry.getMembersUUIDs(false),
                points.getSource(skillType.getSourceType()).getTotalPoints()
        );
    }

}
