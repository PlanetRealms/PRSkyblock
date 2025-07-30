package gg.mylittleplanet.skyblock.planet.requirement;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.requirement.impl.PlanetPointsRequirement;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@UtilityClass
public class PlanetRequirementFactory {

    public static @Nullable PlanetRequirement createRequirement(@NotNull String type, @NotNull JsonObject requirementData) {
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
            default:
                yield null;
        };
    }
}
