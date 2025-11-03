package gg.mylittleplanet.skyblock.planet.skills.level;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public record PlanetSkillLevel(int amount,
                               @NotNull List<@NotNull String> actions) {
}
