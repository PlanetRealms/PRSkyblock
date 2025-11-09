package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.multi_mine;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.jetbrains.annotations.NotNull;

public class MultiMineAbilityHandler extends PetSkinAbilityHandler<MultiMineAbility, MultiMineAbilityContext> {

    @Override
    public void apply(@NotNull MultiMineAbility ability, @NotNull MultiMineAbilityContext context) {
        if (!ability.isViableBlock(context.getEvent().getBlock())) return;

        context.setTimesBroken(ability.getAmount());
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
