package gg.mylittleplanet.skyblock.ability.impl.custom_attribute;

import gg.mylittleplanet.commons.modifier.Modifier;
import gg.mylittleplanet.skyblock.ability.AbilityValueApplyTracker;
import gg.mylittleplanet.skyblock.ability.PlayerAbilityContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

@Setter
@Getter
public class CustomAttributeAbilityContext extends PlayerAbilityContext<CustomAttributeAbility>
    implements AbilityValueApplyTracker<CustomAttributeAbility, Modifier<Double>>
{
    private final @NotNull Map<@NotNull CustomAttributeAbility, @NotNull Modifier<Double>> appliedValues = new HashMap<>();

    public CustomAttributeAbilityContext(@NotNull MLPPlayer player) {
        super(CustomAttributeAbility.class, player);
    }
}
