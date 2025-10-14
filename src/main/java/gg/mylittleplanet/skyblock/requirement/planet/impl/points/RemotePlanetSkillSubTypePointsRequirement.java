package gg.mylittleplanet.skyblock.requirement.planet.impl.points;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.PointStats;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlanetPlayerPointsSkillSource;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirement;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirementContext;
import gg.mylittleplanet.skyblock.requirement.planet.impl.points.RemotePlanetSkillPointsRequirement.DataType;
import gg.mylittleplanet.toolkit.utils.EnumUtils;
import lombok.Getter;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.apache.commons.lang.WordUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Getter
public class RemotePlanetSkillSubTypePointsRequirement extends RemotePlanetRequirement<Integer> {
    private @NotNull PlanetPointsSourceType source;
    private int amount;
    private @NotNull DataType dataType;
    private @NotNull String @NotNull [] subTypes;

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

    @Override
    public @NotNull List<@NotNull TagResolver> getTagResolvers() {
        return List.of(
                Placeholder.parsed("source", EnumUtils.getFancyName(source)),
                Placeholder.parsed("amount", amount + ""),
                Placeholder.parsed("data_type", EnumUtils.getFancyName(dataType)),
                Placeholder.parsed("sub_types", Arrays.stream(this.subTypes)
                        .map(name -> WordUtils.capitalizeFully(name.replace("_", " ")))
                        .collect(Collectors.joining(", "))
                )
        );
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull Object> getTemplateMap() {
        return Map.of(
                "source", source.name(),
                "amount", amount,
                "dataType", dataType.name(),
                "subTypes", subTypes
        );
    }

    @Override
    public void setTemplateValue(@NotNull String key, @NotNull Object value) {
        switch (key) {
            case "source" -> this.source = PlanetPointsSourceType.valueOf((String) value);
            case "amount" -> this.amount = (int) value;
            case "dataType" -> this.dataType = DataType.valueOf((String) value);
            case "subTypes" -> this.subTypes = (String[]) value;
        }
    }
}
