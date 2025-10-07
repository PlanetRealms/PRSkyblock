package gg.mylittleplanet.skyblock.requirement.planet.impl.points;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.PointStats;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlanetPlayerPointsSkillSource;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirement;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirementContext;
import gg.mylittleplanet.skyblock.requirement.planet.impl.points.RemotePlanetSkillPointsRequirement.DataType;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@Getter
public class RemotePlanetSkillSubTypePointsRequirement extends RemotePlanetRequirement<Integer> {
    private final @NotNull PlanetPointsSourceType source;
    private final int amount;
    private final @NotNull DataType dataType;
    private final @NotNull String @NotNull [] subTypes;

    public RemotePlanetSkillSubTypePointsRequirement(@NotNull String metDescription,
                                                     @NotNull String notMetDescription,
                                                     @NotNull List<@NotNull String> notMetActions,
                                                     @NotNull PlanetPointsSourceType source,
                                                     int amount,
                                                     @NotNull DataType dataType,
                                                     @NotNull String @NotNull [] subTypes) {
        super(metDescription, notMetDescription, notMetActions);
        this.source = source;
        this.amount = amount;
        this.dataType = dataType;
        this.subTypes = subTypes;
    }

    @Override
    public boolean isMet(@NotNull RemotePlanetRequirementContext context) {
        final PlanetPlayerPointsSkillSource<String, ?> sourceInstance = (PlanetPlayerPointsSkillSource<String, ?>)
                context.getRemotePlanetData().getPoints().getSource(source);

        double totalCount = 0;
        for (String subType : subTypes) {
            final PointStats pointStats = sourceInstance.getStatForKey(subType);

            final double statCount = switch (dataType) {
                case POINTS -> pointStats.getPoints();
                case COUNT -> pointStats.getCount();
            };

            totalCount += statCount;
        }

        return totalCount >= amount;
    }

    @Override
    public float getProgress(@NotNull RemotePlanetRequirementContext object) {
        final PlanetPlayerPointsSkillSource<String, ?> sourceInstance = (PlanetPlayerPointsSkillSource<String, ?>)
                object.getRemotePlanetData().getPoints().getSource(source);

        double totalCount = 0;
        for (String subType : subTypes) {
            final PointStats pointStats = sourceInstance.getStatForKey(subType);

            final double statCount = switch (dataType) {
                case POINTS -> pointStats.getPoints();
                case COUNT -> pointStats.getCount();
            };

            totalCount += statCount;
        }

        if (amount <= 0)
            return 1.0f;

        return Math.min(1.0f, (float) totalCount / amount);
    }

    @Override
    public @Nullable Integer getCurrentValue(@NotNull RemotePlanetRequirementContext object) {
        final PlanetPlayerPointsSkillSource<String, ?> sourceInstance = (PlanetPlayerPointsSkillSource<String, ?>)
                object.getRemotePlanetData().getPoints().getSource(source);

        double totalCount = 0;
        for (String subType : subTypes) {
            final PointStats pointStats = sourceInstance.getStatForKey(subType);

            final double statCount = switch (dataType) {
                case POINTS -> pointStats.getPoints();
                case COUNT -> pointStats.getCount();
            };

            totalCount += statCount;
        }

        return (int) totalCount;
    }

    @Override
    public @NotNull String getCurrentValueString(@NotNull RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object));
    }
}
