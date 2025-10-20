package gg.mylittleplanet.skyblock.player.pet.skin.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilities;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.attribute.AttributeAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.attribute.AttributeAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.event.PetSkinEquipEvent;
import gg.mylittleplanet.skyblock.player.pet.skin.event.PetSkinUnEquipEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@MLPListener
public class PetSkinEquipListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onSkinEquip(PetSkinEquipEvent event) {
        final PlayerPetInstance petInstance = event.getPetInstance();
        final MLPPlayer player = petInstance.getPlayer();
//        PetSkinAbilities.CUSTOM_ACTION.handle(new CustomActionAbilityContext(
//                petInstance,
//                new ArrayList<>(),
//                new PlayerActionContext(event.getPlayer())
//        ));

        System.out.println("ON EQUIP UNHANDLE");
        // System.out.println("APPLIED ABILITIES = " + PetSkinAbilities.ATTRIBUTE.getAppliedAbilities(player.getPlayerId()));
        PetSkinAbilities.ATTRIBUTE.getAppliedAbilities(player.getPlayerId())
                .forEach(PetSkinAbilities.ATTRIBUTE::unHandleAll);
        System.out.println("AFTER EQUIP UNHANDLE");

        System.out.println("ON EQUIP HANDLE");
        PetSkinAbilities.ATTRIBUTE.handle(new AttributeAbilityContext(petInstance));
        System.out.println("AFTER EQUIP HANDLE");
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onSkinUnEquip(PetSkinUnEquipEvent event) {
        final PlayerPetInstance petInstance = event.getPetInstance();
        final MLPPlayer player = petInstance.getPlayer();

        var abilities = event.getPetSkinItem().abilities().stream()
                .filter(ability -> ability instanceof AttributeAbility)
                .map(ability -> (AttributeAbility) ability)
                .toList();

        System.out.println("ON UNEQUIP UNHANDLE");
        final Map<AttributeAbilityContext, List<AttributeAbility>> entries = new HashMap<>();
        PetSkinAbilities.ATTRIBUTE.getAppliedAbilities(player.getPlayerId()).keySet().stream()
                .map(attributeAbilities -> Map.entry(attributeAbilities, attributeAbilities.getAppliedModifiers()
                                .keySet().stream()
                                .filter(abilities::contains)
                                .toList()
                        )
                )
                .forEach(entry ->
                        entries.computeIfAbsent(entry.getKey(), k -> new ArrayList<>()).addAll(entry.getValue())
                );

        System.out.println("APPLIED ABILITIES = " + PetSkinAbilities.ATTRIBUTE.getAppliedAbilities(player.getPlayerId()));
        System.out.println("ENTRIES = " + entries);
        entries.forEach(PetSkinAbilities.ATTRIBUTE::unHandleAll);
        System.out.println("AFTER UNEQUIP UNHANDLE");

        System.out.println("ON UNEQUIP HANDLE");
        PetSkinAbilities.ATTRIBUTE.handle(new AttributeAbilityContext(petInstance));
        System.out.println("AFTER UNEQUIP HANDLE");
    }
}
