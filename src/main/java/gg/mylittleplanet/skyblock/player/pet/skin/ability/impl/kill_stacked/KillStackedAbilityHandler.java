package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.kill_stacked;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.jetbrains.annotations.NotNull;

public class KillStackedAbilityHandler extends PetSkinAbilityHandler<KillStackedAbility, KillStackedAbilityContext> {

    @Override
    public void handle(@NotNull KillStackedAbility ability, @NotNull KillStackedAbilityContext context) {
        context.setMobsToKill(context.getMobsToKill() + ability.getAmount());
    }
}
