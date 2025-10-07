package gg.mylittleplanet.skyblock.requirement.planet.impl.points;

import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirement;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@Getter
public class RemotePlanetPointsRequirement extends RemotePlanetRequirement<Integer> {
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

    @Override
    public float getProgress(@NotNull RemotePlanetRequirementContext object) {
        final double totalPoints = object.getRemotePlanetData().getPoints().getTotalPoints();
        if (amount <= 0)
            return 1.0f;

        return Math.min(1.0f, (float) totalPoints / amount);
    }

    @Override
    public @Nullable Integer getCurrentValue(@NotNull RemotePlanetRequirementContext object) {
        return (int) object.getRemotePlanetData().getPoints().getTotalPoints();
    }

    @Override
    public @NotNull String getCurrentValueString(@NotNull RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object));
    }
}
