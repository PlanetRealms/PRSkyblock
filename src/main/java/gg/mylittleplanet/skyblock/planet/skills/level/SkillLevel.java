package gg.mylittleplanet.skyblock.planet.skills.level;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public record SkillLevel(int xp,
                         @NotNull List<@NotNull String> actions) {
}
