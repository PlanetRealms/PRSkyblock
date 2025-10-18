package gg.mylittleplanet.skyblock.player.pet.skin.ability;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.KillStackedAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.KillStackedAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.KillStackedAbilityHandler;
import lombok.experimental.UtilityClass;

@UtilityClass
public class PetSkinAbilities {
    public static final PetSkinAbilityExecutor<KillStackedAbility, KillStackedAbilityContext> KILL_STACKED = new PetSkinAbilityExecutor<>(new KillStackedAbilityHandler());
}
