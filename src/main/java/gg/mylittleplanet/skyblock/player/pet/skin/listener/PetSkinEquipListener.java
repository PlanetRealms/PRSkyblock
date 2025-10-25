package gg.mylittleplanet.skyblock.player.pet.skin.listener;

import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.*;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.attribute.AttributeAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_action.CustomActionAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.momentum.MomentumTimeAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.potion.PotionAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_attribute.CustomAttributeAbilityContext;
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
        PetSkinAbilities.CUSTOM_ACTION.handle(new CustomActionAbilityContext(
                petInstance,
                new ArrayList<>(),
                new PlayerActionContext(event.getPlayer())
        ));

        this.handleApply(PetSkinAbilities.ATTRIBUTE, new AttributeAbilityContext(petInstance));
        this.handleApply(PetSkinAbilities.POTION, new PotionAbilityContext(petInstance));
        this.handleApply(PetSkinAbilities.MOMENTUM_TIME, new MomentumTimeAbilityContext(petInstance));
        this.handleApply(PetSkinAbilities.CUSTOM_ATTRIBUTE, new CustomAttributeAbilityContext(petInstance));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onSkinUnEquip(PetSkinUnEquipEvent event) {
        final PlayerPetInstance petInstance = event.getPetInstance();
        this.handleUnApply(PetSkinAbilities.ATTRIBUTE, new AttributeAbilityContext(petInstance));
        this.handleUnApply(PetSkinAbilities.POTION, new PotionAbilityContext(petInstance));
        this.handleUnApply(PetSkinAbilities.MOMENTUM_TIME, new MomentumTimeAbilityContext(petInstance));
        this.handleUnApply(PetSkinAbilities.CUSTOM_ATTRIBUTE, new CustomAttributeAbilityContext(petInstance));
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
