package gg.mylittleplanet.skyblock.ability.impl.grinding_action;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import gg.mylittleplanet.skyblock.actions.CustomActionManager;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class GrindingActionAbilityExecutor extends AbilityExecutor<GrindingActionAbility, GrindingActionAbilityExecutionContext> {

    @Override
    public boolean apply(@NotNull GrindingActionAbility ability, @NotNull GrindingActionAbilityExecutionContext context) {
        final CustomActionManager actionManager = INSTANCE.getCustomActionManager();

        actionManager.runAction(
                context.getActionContext(),
                ability.getActions(),
                new HashMap<>()
        );
        return true;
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
