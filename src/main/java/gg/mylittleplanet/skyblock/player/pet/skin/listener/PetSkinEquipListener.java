package gg.mylittleplanet.skyblock.player.pet.skin.listener;

import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilities;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.attribute.AttributeAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_action.CustomActionAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.event.PetSkinEquipEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.ArrayList;

@MLPListener
public class PetSkinEquipListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onSkinEquip(PetSkinEquipEvent event) {
        final PlayerPetInstance petInstance = event.getPetInstance();
        PetSkinAbilities.CUSTOM_ACTION.handle(new CustomActionAbilityContext(
                petInstance,
                new ArrayList<>(),
                new PlayerActionContext(event.getPlayer())
        ));
        PetSkinAbilities.ATTRIBUTE.handle(new AttributeAbilityContext(petInstance));
    }
}
