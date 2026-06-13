package com.planetrealms.skyblock.ability.impl.custom_attribute;

import com.planetrealms.commons.modifier.Modifier;
import com.planetrealms.skyblock.ability.AbilityValueApplyTracker;
import com.planetrealms.skyblock.ability.execution.impl.PlayerAbilityExecutionContext;
import com.planetrealms.skyblock.player.PRPlayer;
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

    private final @NotNull Object source;

    public CustomAttributeAbilityExecutionContext(@NotNull PRPlayer player, @NotNull Object source) {
        super(CustomAttributeAbility.class, player);
        this.source = source;
    }
}
