package gg.mylittleplanet.skyblock.player.pet.skin.listener;

import gg.mylittleplanet.skyblock.ability.BaseAbility;
import gg.mylittleplanet.skyblock.ability.BaseAbilityContext;
import gg.mylittleplanet.skyblock.ability.impl.attribute.AttributeAbilityContext;
import gg.mylittleplanet.skyblock.ability.impl.custom_action.CustomActionAbilityContext;
import gg.mylittleplanet.skyblock.ability.impl.custom_attribute.CustomAttributeAbilityContext;
import gg.mylittleplanet.skyblock.ability.impl.potion.PotionAbilityContext;
import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityExecution;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilities;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityExecutor;
import gg.mylittleplanet.skyblock.player.pet.skin.item.PetSkinItem;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@UtilityClass
public class PetSkinEquipHandler {

    public void onSkinEquip(@NotNull PlayerPetInstance petInstance, @NotNull PetSkinItem item) {
        final var mlpPlayer = petInstance.getPlayer();
        final var player = mlpPlayer.getOnlinePlayer();

        PetAbilities.CUSTOM_ACTION.handle(new PetAbilityExecution<>(
                new CustomActionAbilityContext(
                        new ArrayList<>(),
                        new PlayerActionContext(petInstance.getPlayer())
                ),
                petInstance
        ));

        handleApply(PetAbilities.ATTRIBUTE, new AttributeAbilityContext(player), petInstance);
        handleApply(PetAbilities.POTION, new PotionAbilityContext(player), petInstance);
        handleApply(PetAbilities.CUSTOM_ATTRIBUTE, new CustomAttributeAbilityContext(mlpPlayer), petInstance);
    }

    public void onSkinUnEquip(@NotNull PlayerPetInstance petInstance, @NotNull PetSkinItem item) {
        handleUnApply(PetAbilities.ATTRIBUTE, petInstance);
        handleUnApply(PetAbilities.POTION, petInstance);
        handleUnApply(PetAbilities.CUSTOM_ATTRIBUTE, petInstance);
    }

    private <
            T extends BaseAbility,
            C extends BaseAbilityContext<T>
            >
    void handleApply(PetAbilityExecutor<T, C> executor, C context, PlayerPetInstance petInstance) {
        final MLPPlayer player = petInstance.getPlayer();

        executor.getAppliedAbilities(player.getPlayerId())
                .forEach(executor::unHandleAll);
        executor.handle(new PetAbilityExecution<>(context, petInstance));
    }

    private <
            T extends BaseAbility,
            C extends BaseAbilityContext<T>
            >
    void handleUnApply(PetAbilityExecutor<T, C> executor, PlayerPetInstance petInstance) {
        final MLPPlayer player = petInstance.getPlayer();
        final Map<PetAbilityExecution<T, C>, List<T>> entries = Map.copyOf(executor.getAppliedAbilities(player.getPlayerId()));
        entries.forEach(executor::unHandleAll);
    }
}
