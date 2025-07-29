package gg.mylittleplanet.skyblock.planet.requirement;

import com.google.gson.JsonObject;
import gg.mylittleplanet.skyblock.planet.requirement.impl.PlanetPointsRequirement;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@UtilityClass
public class PlanetRequirementFactory {

    public static @Nullable PlanetRequirement createRequirement(@NotNull  String type, @NotNull JsonObject requirementData) {
        final String metDescription = requirementData.get("metDescription").getAsString();
        final String notMetDescription = requirementData.get("notMetDescription").getAsString();

        return switch (type.toUpperCase()) {
            case "PLANET_POINTS": {
                final int points = requirementData.get("points").getAsInt();
                yield new PlanetPointsRequirement(metDescription, notMetDescription, points);
            }
            default: yield null;
        };
    }
}
