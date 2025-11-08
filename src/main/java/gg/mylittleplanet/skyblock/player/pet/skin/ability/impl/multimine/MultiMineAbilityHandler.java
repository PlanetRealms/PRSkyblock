package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.multimine;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class MultiMineAbilityHandler extends PetSkinAbilityHandler<MultiMineAbility, MultiMineAbilityContext> {

    @Override
    public void apply(@NotNull MultiMineAbility ability, @NotNull MultiMineAbilityContext context) {
        if (!ability.isViableBlock(context.getEvent().getBlock())) return;

        context.setBlocksBroken(ability.getAmount());
        INSTANCE.getTaskScheduler().schedule(new MultiMineAbilityTask(ability, context));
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
