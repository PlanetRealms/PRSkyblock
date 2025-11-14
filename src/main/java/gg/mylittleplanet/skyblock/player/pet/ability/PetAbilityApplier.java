package gg.mylittleplanet.skyblock.player.pet.ability;

import gg.mylittleplanet.skyblock.ability.Ability;
import gg.mylittleplanet.skyblock.ability.AbilityRegistry;
import gg.mylittleplanet.skyblock.ability.execution.AbilitiesHandler;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.attribute.AttributeAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.custom_action.CustomActionAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.custom_attribute.CustomAttributeAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.potion.PotionAbilityExecutionContext;
import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@UtilityClass
public class PetAbilityApplier {

    public enum ApplySource {
        PET,
        PET_SKIN
    }

    public static void applyOnEquipAbilities(@NotNull AbilityRegistry<PetAbilityExecution> abilityRegistry,
                                             @NotNull PlayerPetInstance petInstance,
                                             @NotNull ApplySource source) {
        final var mlpPlayer = petInstance.getPlayer();
        final var player = mlpPlayer.getOnlinePlayer();

        abilityRegistry.CUSTOM_ACTION.handle(new PetAbilityExecution(
                new CustomActionAbilityExecutionContext(
                        new ArrayList<>(),
                        new PlayerActionContext(petInstance.getPlayer())
                ),
                petInstance
        ));

        handleApply(abilityRegistry.ATTRIBUTE, new AttributeAbilityExecutionContext(player), petInstance);
        handleApply(abilityRegistry.POTION, new PotionAbilityExecutionContext(player), petInstance);
        handleApply(abilityRegistry.CUSTOM_ATTRIBUTE, new CustomAttributeAbilityExecutionContext(
                mlpPlayer,
                source
        ), petInstance);
    }

    public void unApplyOnEquipAbilities(@NotNull AbilityRegistry<PetAbilityExecution> abilityRegistry,
                                        @NotNull PlayerPetInstance petInstance) {
        handleUnApply(abilityRegistry.ATTRIBUTE, petInstance);
        handleUnApply(abilityRegistry.POTION, petInstance);
        handleUnApply(abilityRegistry.CUSTOM_ATTRIBUTE, petInstance);
    }

    public static <
            T extends Ability,
            C extends AbilityExecutionContext<T>
            >
    void handleApply(AbilitiesHandler<T, C, PetAbilityExecution> executor, C context, PlayerPetInstance petInstance) {
        final MLPPlayer player = petInstance.getPlayer();

        ((PetAbilitiesHandler<T, C>) executor).getAppliedAbilities(player.getPlayerId())
                .forEach(executor::unHandleAll);
        executor.handle(new PetAbilityExecution(context, petInstance));
    }

    public static <
            T extends Ability,
            C extends AbilityExecutionContext<T>
            >
    void handleUnApply(AbilitiesHandler<T, C, PetAbilityExecution> executor, PlayerPetInstance petInstance) {
        final MLPPlayer player = petInstance.getPlayer();
        final Map<PetAbilityExecution, List<T>> entries = Map.copyOf(
                ((PetAbilitiesHandler<T, C>) executor).getAppliedAbilities(player.getPlayerId())
        );
        entries.forEach(executor::unHandleAll);
    }
}
