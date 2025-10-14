package gg.mylittleplanet.skyblock.requirement.planet.impl.points;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlanetPlayerPointsSkillSource;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirement;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirementContext;
import gg.mylittleplanet.toolkit.utils.EnumUtils;
import lombok.Getter;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

@Getter
public class RemotePlanetSkillPointsRequirement extends RemotePlanetRequirement<Integer> {
    private @NotNull PlanetPointsSourceType source;
    private int amount;
    private @NotNull DataType dataType;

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

    @Override
    public float getProgress(@NotNull RemotePlanetRequirementContext object) {
        if (amount <= 0)
            return 1.0f;

        final PlanetPlayerPointsSkillSource<String, ?> sourceInstance = (PlanetPlayerPointsSkillSource<String, ?>)
                object.getRemotePlanetData().getPoints().getSource(source);

        final double statCount = switch (dataType) {
            case POINTS -> sourceInstance.getTotalPoints();
            case COUNT -> sourceInstance.getTotalCount();
        };

        return Math.min(1.0f, (float) statCount / amount);
    }

    @Override
    public @Nullable Integer getCurrentValue(@NotNull RemotePlanetRequirementContext object) {
        final PlanetPlayerPointsSkillSource<String, ?> sourceInstance = (PlanetPlayerPointsSkillSource<String, ?>)
                object.getRemotePlanetData().getPoints().getSource(source);

        return switch (dataType) {
            case POINTS -> (int) sourceInstance.getTotalPoints();
            case COUNT -> sourceInstance.getTotalCount();
        };
    }

    @Override
    public @NotNull String getCurrentValueString(@NotNull RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object));
    }

    @Override
    public @NotNull List<@NotNull TagResolver> getTagResolvers() {
        return List.of(
                Placeholder.parsed("source", EnumUtils.getFancyName(source)),
                Placeholder.parsed("amount", amount + ""),
                Placeholder.parsed("data_type", EnumUtils.getFancyName(dataType))
        );
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull Object> getTemplateMap() {
        return Map.of(
                "source", source.name(),
                "amount", amount,
                "dataType", dataType.name()
        );
    }

    @Override
    public void setTemplateValue(@NotNull String key, @NotNull Object value) {
        switch (key) {
            case "source" -> this.source = PlanetPointsSourceType.valueOf((String) value);
            case "amount" -> this.amount = (int) value;
            case "dataType" -> this.dataType = DataType.valueOf((String) value);
        }
    }

    public enum DataType {
        POINTS,
        COUNT
    }
}
