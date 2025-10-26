package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_attribute;

import gg.mylittleplanet.commons.modifier.Modifier;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.AppliedValueTracker;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

@Setter
@Getter
public class CustomAttributeAbilityContext extends PetSkinAbilityContext<CustomAttributeAbility>
    implements AppliedValueTracker<CustomAttributeAbility, Modifier<Double>>
{
    private final @NotNull Map<@NotNull CustomAttributeAbility, @NotNull Modifier<Double>> appliedValues = new HashMap<>();

    public CustomAttributeAbilityContext(@NotNull PlayerPetInstance petInstance) {
        super(CustomAttributeAbility.class, petInstance);
    }
}
