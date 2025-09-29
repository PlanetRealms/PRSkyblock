package gg.mylittleplanet.skyblock.requirement.planet.impl.points;

import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirement;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Getter
public class RemotePlanetPointsRequirement extends RemotePlanetRequirement {
    private final int amount;

    public RemotePlanetPointsRequirement(@NotNull String metDescription,
                                         @NotNull String notMetDescription,
                                         @NotNull List<@NotNull String> notMetActions,
                                         int amount) {
        super(metDescription, notMetDescription, notMetActions);
        this.amount = amount;
    }

    @Override
    public boolean isMet(@NotNull RemotePlanetRequirementContext context) {
        final double totalPoints = context.getRemotePlanetData().getPoints().getTotalPoints();

        return totalPoints >= amount;
    }
}
