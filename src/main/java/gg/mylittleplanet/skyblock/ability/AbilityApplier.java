package gg.mylittleplanet.skyblock.ability;

import gg.mylittleplanet.skyblock.ability.execution.AbilitiesHandler;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecution;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.attribute.AttributeAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.custom_attribute.CustomAttributeAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.hold.HoldAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.potion.PotionAbilityExecutionContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public abstract class AbilityApplier<E extends AbilityExecution, S> {
    protected final @NotNull MLPPlayer mlpPlayer;
    protected final @NotNull AbilityRegistry<E> abilityRegistry;

    public void applyOnEquipAbilities(@NotNull S source) {
        final var player = mlpPlayer.getOnlinePlayer();
        if (player == null) return;

//        abilityRegistry.CUSTOM_ACTION.handle(new PetAbilityExecution(
//                new CustomActionAbilityExecutionContext(
//                        new ArrayList<>(),
//                        new PlayerActionContext(mlpPlayer)
//                )
//        ));

        handleApply(abilityRegistry.ATTRIBUTE, new AttributeAbilityExecutionContext(player));
        handleApply(abilityRegistry.POTION, new PotionAbilityExecutionContext(player));
        handleApply(abilityRegistry.CUSTOM_ATTRIBUTE, new CustomAttributeAbilityExecutionContext(
                mlpPlayer,
                source
        ));
        handleApply(abilityRegistry.HOLD, new HoldAbilityExecutionContext(mlpPlayer, player.getInventory().getItemInMainHand()));
    }

    public void unApplyOnEquipAbilities() {
        handleUnApply(abilityRegistry.ATTRIBUTE);
        handleUnApply(abilityRegistry.POTION);
        handleUnApply(abilityRegistry.CUSTOM_ATTRIBUTE);
        handleUnApply(abilityRegistry.HOLD);
    }

    public abstract <
            T extends Ability,
            C extends AbilityExecutionContext<T>
            >
    void handleApply(@NotNull AbilitiesHandler<T, C, E> executor, @NotNull C context);

    public abstract <
            T extends Ability,
            C extends AbilityExecutionContext<T>
            >
    void handleUnApply(@NotNull AbilitiesHandler<T, C, E> executor);
}
