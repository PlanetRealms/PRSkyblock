package gg.mylittleplanet.skyblock.requirement;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.requirement.planet.impl.PlanetPointsRequirement;
import gg.mylittleplanet.skyblock.requirement.player.impl.PlayerEconomyRequirement;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@UtilityClass
public class RequirementFactory {

    public static @Nullable Requirement<?> createRequirement(@NotNull String type, @NotNull JsonObject requirementData) {
        final String metDescription = requirementData.get("metDescription").getAsString();
        final String notMetDescription = requirementData.get("notMetDescription").getAsString();
        final List<String> notMetActions = requirementData.has("notMetActions")
                ? requirementData.getAsJsonArray("notMetActions").asList().stream()
                .map(JsonElement::getAsString)
                .toList()
                : List.of();

        return switch (type.toUpperCase()) {
            case "PLANET_POINTS": {
                final PlanetPointsSourceType source = PlanetPointsSourceType.valueOf(requirementData.get("source").getAsString().toUpperCase());
                final int points = requirementData.get("amount").getAsInt();
                yield new PlanetPointsRequirement(metDescription, notMetDescription, notMetActions, source, points);
            }
            case "PLAYER_ECONOMY": {
                final MLPEconomyType economyType = MLPEconomyType.valueOf(requirementData.get("economyType").getAsString().toUpperCase());
                final long amount = requirementData.get("amount").getAsLong();
                yield new PlayerEconomyRequirement(metDescription, notMetDescription, notMetActions, economyType, amount);
            }
            default:
                yield null;
        };
    }
}
