package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.kill_stacked;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.jetbrains.annotations.NotNull;

public class KillStackedAbilityHandler extends PetSkinAbilityHandler<KillStackedAbility, KillStackedAbilityContext> {

    @Override
    public void apply(@NotNull KillStackedAbility ability, @NotNull KillStackedAbilityContext context) {
        context.setMobsToKill(context.getMobsToKill() + ability.getAmount());
    }

    @Override
    public int compare(@NotNull KillStackedAbilityContext context, @NotNull KillStackedAbility ability, @NotNull KillStackedAbility other) {
        return Integer.compare(ability.getAmount(), other.getAmount());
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
