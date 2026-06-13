package com.planetrealms.skyblock.ability.impl.grinding_action;

import com.planetrealms.skyblock.ability.execution.AbilityExecutionContext;
import com.planetrealms.skyblock.actions.context.ActionContext;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class GrindingActionAbilityExecutionContext extends AbilityExecutionContext<GrindingActionAbility> {
    private final @NotNull PlanetSkillType skillType;
    private final @NotNull ActionContext actionContext;

    public GrindingActionAbilityExecutionContext(@NotNull PlanetSkillType skillType,
                                                 @NotNull ActionContext actionContext) {
        super(GrindingActionAbility.class);
        this.skillType = skillType;
        this.actionContext = actionContext;
    }
}
