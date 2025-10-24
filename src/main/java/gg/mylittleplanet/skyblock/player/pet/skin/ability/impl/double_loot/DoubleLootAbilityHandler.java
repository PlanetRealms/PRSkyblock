package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.double_loot;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.jetbrains.annotations.NotNull;

public class DoubleLootAbilityHandler extends PetSkinAbilityHandler<DoubleLootAbility, DoubleLootAbilityContext> {

    @Override
    public void apply(@NotNull DoubleLootAbility ability, @NotNull DoubleLootAbilityContext context) {
        if (ability.getActionType() != context.getEvent().getActionType()) return;

        context.getEvent().callEvent(); // call it again to get double loot
    }

    @Override
    public int compare(@NotNull DoubleLootAbilityContext context, @NotNull DoubleLootAbility ability, @NotNull DoubleLootAbility other) {
        return Float.compare(ability.getChance(), other.getChance());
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
