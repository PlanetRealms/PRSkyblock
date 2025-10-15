package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.jetbrains.annotations.NotNull;

public class KillStackedAbilityHandler extends PetSkinAbilityHandler<KillStackedAbility, KillStackedAbilityContext> {

    @Override
    public void handleIfChancePass(@NotNull KillStackedAbility ability, @NotNull KillStackedAbilityContext context) {
        context.setMobsToKill(context.getMobsToKill() + ability.getAmount());
    }
}
