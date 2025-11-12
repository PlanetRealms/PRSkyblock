package gg.mylittleplanet.skyblock.ability.impl.custom_action;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import gg.mylittleplanet.skyblock.actions.CustomActionManager;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

public class CustomActionAbilityExecutor extends AbilityExecutor<CustomActionAbility, CustomActionAbilityExecutionContext> {

    @Override
    public boolean apply(@NotNull CustomActionAbility ability, @NotNull CustomActionAbilityExecutionContext context) {
        final CustomActionManager actionManager = MLPSkyblock.INSTANCE.getCustomActionManager();

        actionManager.runAction(
                context.getActionContext(),
                ability.getActions(),
                new HashMap<>()
        );
        return true;
    }

    @Override
    public boolean isComparable() {
        return true;
    }

    @Override
    public boolean isApplyOnEquip() {
        return false;
    }
}
