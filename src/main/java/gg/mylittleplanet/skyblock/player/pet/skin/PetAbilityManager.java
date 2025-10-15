package gg.mylittleplanet.skyblock.player.pet.skin;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import org.bukkit.event.HandlerList;

public class PetAbilityManager {

    public void reload() {
        MLPSkyblock.INSTANCE.getListeners().stream()
                .filter(PetSkinAbility.class::isInstance)
                .forEach(HandlerList::unregisterAll);
    }
}
