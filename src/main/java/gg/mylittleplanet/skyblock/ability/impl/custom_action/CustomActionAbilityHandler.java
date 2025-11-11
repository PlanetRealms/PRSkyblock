package gg.mylittleplanet.skyblock.ability.impl.custom_action;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.ability.BaseAbilityHandler;
import gg.mylittleplanet.skyblock.actions.CustomActionManager;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

public class CustomActionAbilityHandler extends BaseAbilityHandler<CustomActionAbility, CustomActionAbilityContext> {

    @Override
    public void apply(@NotNull CustomActionAbility ability, @NotNull CustomActionAbilityContext context) {
        final CustomActionManager actionManager = MLPSkyblock.INSTANCE.getCustomActionManager();

        actionManager.runAction(
                context.getActionContext(),
                ability.getActions(),
                new HashMap<>()
        );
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
