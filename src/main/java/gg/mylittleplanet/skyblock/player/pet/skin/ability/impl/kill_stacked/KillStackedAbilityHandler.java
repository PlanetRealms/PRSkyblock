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
        final double chanceA = ability.getChance() > 1.0f ? ability.getChance() / 100.0 : ability.getChance();
        final double chanceB = other.getChance() > 1.0f ? other.getChance() / 100.0 : other.getChance();

        final double expectedA = ability.getAmount() * chanceA;
        final double expectedB = other.getAmount() * chanceB;

        return Double.compare(expectedA, expectedB);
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
