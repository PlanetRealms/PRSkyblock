package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.double_loot;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class DoubleOreAbilityHandler extends PetSkinAbilityHandler<DoubleOreAbility, DoubleOreAbilityContext> {

    @Override
    public void apply(@NotNull DoubleOreAbility ability, @NotNull DoubleOreAbilityContext context) {
        context.setBlocksBroken(ability.getAmount());
        INSTANCE.getTaskScheduler().schedule(new DoubleOreAbilityTask(ability, context));
    }

    @Override
    public boolean isComparable() {
        return false;
    }

    @Override
    public boolean isApplyOnEquip() {
        return false;
    }

}
