package com.planetrealms.skyblock.requirement.planet.impl.points;

import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class RemotePlanetPointsRequirement extends RemotePlanetRequirement<Integer> {
    private int amount;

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

    @Override
    public @NotNull Map<@NotNull String, @NotNull String> getPlaceholders() {
        return Map.of(
                "amount", amount + ""
        );
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull Object> getTemplateMap() {
        return Map.of(
                "amount", this.amount
        );
    }

    @Override
    public void setTemplateValue(@NotNull String key, @NotNull Object value) {
        if (key.equals("amount"))
            this.amount = (int) value;
    }
}
