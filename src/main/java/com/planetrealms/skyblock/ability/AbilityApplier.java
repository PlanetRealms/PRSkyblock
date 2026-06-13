package com.planetrealms.skyblock.ability;

import com.planetrealms.skyblock.ability.execution.AbilitiesHandler;
import com.planetrealms.skyblock.ability.execution.AbilityExecution;
import com.planetrealms.skyblock.ability.execution.AbilityExecutionContext;
import com.planetrealms.skyblock.ability.impl.attribute.AttributeAbilityExecutionContext;
import com.planetrealms.skyblock.ability.impl.custom_attribute.CustomAttributeAbilityExecutionContext;
import com.planetrealms.skyblock.ability.impl.hold.HoldAbilityExecutionContext;
import com.planetrealms.skyblock.ability.impl.potion.PotionAbilityExecutionContext;
import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public abstract class AbilityApplier<E extends AbilityExecution, S> {
    protected final @NotNull PRPlayer PRPlayer;
    protected final @NotNull AbilityRegistry<E> abilityRegistry;

    public void applyOnEquipAbilities(@NotNull S source) {
        final var player = PRPlayer.getOnlinePlayer();
        if (player == null) return;

//        abilityRegistry.CUSTOM_ACTION.handle(new PetAbilityExecution(
//                new CustomActionAbilityExecutionContext(
//                        new ArrayList<>(),
//                        new PlayerActionContext(PRPlayer)
//                )
//        ));

        handleApply(abilityRegistry.ATTRIBUTE, new AttributeAbilityExecutionContext(player));
        handleApply(abilityRegistry.POTION, new PotionAbilityExecutionContext(player));
        handleApply(abilityRegistry.CUSTOM_ATTRIBUTE, new CustomAttributeAbilityExecutionContext(
                PRPlayer,
                source
        ));
        handleApply(abilityRegistry.HOLD, new HoldAbilityExecutionContext(PRPlayer, player.getInventory().getItemInMainHand()));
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
