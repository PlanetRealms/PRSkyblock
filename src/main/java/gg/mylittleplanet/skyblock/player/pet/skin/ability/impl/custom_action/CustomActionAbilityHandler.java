package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_action;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.actions.CustomActionManager;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

public class CustomActionAbilityHandler extends PetSkinAbilityHandler<CustomActionAbility, CustomActionAbilityContext> {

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
    public int compare(@NotNull CustomActionAbilityContext context, @NotNull CustomActionAbility ability, @NotNull CustomActionAbility other) {
        return 0;
    }

    @Override
    public boolean isApplyOnEquip() {
        return false;
    }
}
