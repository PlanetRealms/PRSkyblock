package gg.mylittleplanet.skyblock.requirement.planet.impl.points;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlanetPlayerPointsSkillSource;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirement;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Getter
public class RemotePlanetSkillPointsRequirement extends RemotePlanetRequirement {
    private final @NotNull PlanetPointsSourceType source;
    private final int amount;
    private final @NotNull DataType dataType;

    public RemotePlanetSkillPointsRequirement(@NotNull String metDescription,
                                              @NotNull String notMetDescription,
                                              @NotNull List<@NotNull String> notMetActions,
                                              @NotNull PlanetPointsSourceType source,
                                              int amount,
                                              @NotNull DataType dataType) {
        super(metDescription, notMetDescription, notMetActions);
        this.source = source;
        this.amount = amount;
        this.dataType = dataType;
    }

    @Override
    public boolean isMet(@NotNull RemotePlanetRequirementContext context) {
        final PlanetPlayerPointsSkillSource<String, ?> sourceInstance = (PlanetPlayerPointsSkillSource<String, ?>)
                context.getRemotePlanetData().getPoints().getSource(source);

        final double statCount = switch (dataType) {
            case POINTS -> sourceInstance.getTotalPoints();
            case COUNT -> sourceInstance.getTotalCount();
        };

        return statCount >= amount;
    }

    public enum DataType {
        POINTS,
        COUNT
    }
}
