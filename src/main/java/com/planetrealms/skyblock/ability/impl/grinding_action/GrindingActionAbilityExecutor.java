package com.planetrealms.skyblock.ability.impl.grinding_action;

import com.planetrealms.skyblock.ability.execution.AbilityExecutor;
import com.planetrealms.skyblock.actions.CustomActionManager;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class GrindingActionAbilityExecutor extends AbilityExecutor<GrindingActionAbility, GrindingActionAbilityExecutionContext> {

    @Override
    public boolean apply(@NotNull GrindingActionAbility ability, @NotNull GrindingActionAbilityExecutionContext context) {
        final CustomActionManager actionManager = INSTANCE.getCustomActionManager();

        // FIXME this is same as CustomActionAbilityExecutor WTF??
        return actionManager.runActionAsync(
                context.getActionContext(),
                ability.getActions(),
                new HashMap<>(),
                true
        ).join();
    }

    @Override
    public boolean isComparable() {
        return false;
    }

    @Override
    public boolean isApplyOnEquip() {
        return false;
    }

    @Override
    public boolean isCorrectType(@NotNull GrindingActionAbilityExecutionContext context, @NotNull GrindingActionAbility ability) {
        return ability.getSkillType() == context.getSkillType();
    }
}
