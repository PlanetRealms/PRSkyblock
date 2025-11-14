package gg.mylittleplanet.skyblock.ability.impl.custom_attribute;

import gg.mylittleplanet.commons.modifier.Modifier;
import gg.mylittleplanet.skyblock.ability.AbilityValueApplyTracker;
import gg.mylittleplanet.skyblock.ability.execution.impl.PlayerAbilityExecutionContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityApplier;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

@Setter
@Getter
public class CustomAttributeAbilityExecutionContext extends PlayerAbilityExecutionContext<CustomAttributeAbility>
    implements AbilityValueApplyTracker<CustomAttributeAbility, Modifier<Double>>
{
    private final @NotNull Map<@NotNull CustomAttributeAbility, @NotNull Modifier<Double>> appliedValues = new HashMap<>();

    private final @NotNull PetAbilityApplier.ApplySource source;

    public CustomAttributeAbilityExecutionContext(@NotNull MLPPlayer player, @NotNull PetAbilityApplier.ApplySource source) {
        super(CustomAttributeAbility.class, player);
        this.source = source;
    }
}
