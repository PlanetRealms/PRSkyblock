package gg.mylittleplanet.skyblock.ability.impl.grinding_action;

import gg.mylittleplanet.skyblock.ability.Ability;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Getter
public class GrindingActionAbility extends Ability {
    private final @NotNull PlanetSkillType skillType;
    private final @NotNull List<@NotNull String> actions;

    public GrindingActionAbility(float chance, @NotNull PlanetSkillType skillType, @NotNull List<@NotNull String> actions) {
        super(chance);
        this.skillType = skillType;
        this.actions = actions;
    }

    @Override
    public boolean isSameAs(@NotNull Ability other) {
        if (!(other instanceof GrindingActionAbility otherGrinding)) return false;
        return this.skillType == otherGrinding.skillType;
    }
}
