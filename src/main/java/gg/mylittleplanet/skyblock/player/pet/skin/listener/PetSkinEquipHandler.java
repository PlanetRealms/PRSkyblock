package gg.mylittleplanet.skyblock.player.pet.skin.listener;

import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.*;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.attribute.AttributeAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_action.CustomActionAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.potion.PotionAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_attribute.CustomAttributeAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.item.PetSkinItem;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@UtilityClass
public class PetSkinEquipHandler {

    public void onSkinEquip(@NotNull PlayerPetInstance petInstance, @NotNull PetSkinItem item) {
        System.out.println("SKIN EQUIP HANDLE");
        PetSkinAbilities.CUSTOM_ACTION.handle(new CustomActionAbilityContext(
                petInstance,
                new ArrayList<>(),
                new PlayerActionContext(petInstance.getPlayer())
        ));

        handleApply(PetSkinAbilities.ATTRIBUTE, new AttributeAbilityContext(petInstance));
        handleApply(PetSkinAbilities.POTION, new PotionAbilityContext(petInstance));
        handleApply(PetSkinAbilities.CUSTOM_ATTRIBUTE, new CustomAttributeAbilityContext(petInstance));
    }

    public void onSkinUnEquip(@NotNull PlayerPetInstance petInstance, @NotNull PetSkinItem item) {
        System.out.println("SKIN UNEQUIP HANDLE");
        handleUnApply(PetSkinAbilities.ATTRIBUTE, new AttributeAbilityContext(petInstance));
        handleUnApply(PetSkinAbilities.POTION, new PotionAbilityContext(petInstance));
        handleUnApply(PetSkinAbilities.CUSTOM_ATTRIBUTE, new CustomAttributeAbilityContext(petInstance));
    }

    private <
            T extends PetSkinAbility,
            C extends PetSkinAbilityContext<T>
            >
    void handleApply(PetSkinAbilityExecutor<T, C> executor, C context) {
        final MLPPlayer player = context.getPetInstance().getPlayer();

        executor.getAppliedAbilities(player.getPlayerId())
                .forEach(executor::unHandleAll);
        executor.handle(context);
    }

    private <
            T extends PetSkinAbility,
            C extends PetSkinAbilityContext<T>
            >
    void handleUnApply(PetSkinAbilityExecutor<T, C> executor, C context) {
        final MLPPlayer player = context.getPetInstance().getPlayer();
        final Map<C, List<T>> entries = new HashMap<>();

        if (context instanceof AppliedValueTracker) {
            // THIS IS SO UGLY BUT IDK WHETHER TO MAKE A NEW METHOD JUST FOR THIS
            executor.getAppliedAbilities(player.getPlayerId()).keySet().stream()
                    .map(attributeAbilities -> Map.entry(attributeAbilities, ((AppliedValueTracker<T, ?>) attributeAbilities).getAppliedValues().keySet()))
                    .forEach(entry ->
                            entries.computeIfAbsent(entry.getKey(), k -> new ArrayList<>()).addAll(entry.getValue())
                    );
            System.out.println("Unhandling this context: " + context);
        }else{
            entries.putAll(executor.getAppliedAbilities(player.getPlayerId()));
        }

        entries.forEach(executor::unHandleAll);
        executor.handle(context);
    }
}
