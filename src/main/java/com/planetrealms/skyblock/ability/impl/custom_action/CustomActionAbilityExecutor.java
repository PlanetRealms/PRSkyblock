package com.planetrealms.skyblock.ability.impl.custom_action;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.ability.execution.AbilityExecutor;
import com.planetrealms.skyblock.actions.CustomActionManager;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

public class CustomActionAbilityExecutor extends AbilityExecutor<CustomActionAbility, CustomActionAbilityExecutionContext> {

    @Override
    public boolean apply(@NotNull CustomActionAbility ability, @NotNull CustomActionAbilityExecutionContext context) {
        final CustomActionManager actionManager = PRSkyblock.INSTANCE.getCustomActionManager();

        return actionManager.runActionAsync(
                        context.getActionContext(),
                        ability.getActions(),
                        new HashMap<>(),
                        true
                )
                .join();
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
