package gg.mylittleplanet.skyblock.player.pet.skin.ability;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_action.CustomActionAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_action.CustomActionAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_action.CustomActionAbilityHandler;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.kill_stacked.KillStackedAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.kill_stacked.KillStackedAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.kill_stacked.KillStackedAbilityHandler;
import lombok.experimental.UtilityClass;

@UtilityClass
public class PetSkinAbilities {
    public static final PetSkinAbilityExecutor<KillStackedAbility, KillStackedAbilityContext> KILL_STACKED = new PetSkinAbilityExecutor<>(new KillStackedAbilityHandler());
    public static final PetSkinAbilityExecutor<CustomActionAbility, CustomActionAbilityContext> CUSTOM_ACTION = new PetSkinAbilityExecutor<>(new CustomActionAbilityHandler());
}
