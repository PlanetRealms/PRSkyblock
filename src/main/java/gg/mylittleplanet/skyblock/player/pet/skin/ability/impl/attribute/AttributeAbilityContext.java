package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.attribute;

import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.attribute.AttributeModifier;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Setter
@Getter
public class AttributeAbilityContext extends PetSkinAbilityContext<AttributeAbility> {
    private final @NotNull Map<@NotNull AttributeAbility, @NotNull List<AttributeModifier>> appliedModifiers = new HashMap<>();

    public AttributeAbilityContext(@NotNull PlayerPetInstance petInstance) {
        super(AttributeAbility.class, petInstance);
    }
}
