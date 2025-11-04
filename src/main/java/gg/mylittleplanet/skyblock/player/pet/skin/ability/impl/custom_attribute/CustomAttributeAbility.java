package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_attribute;

import gg.mylittleplanet.commons.modifier.ModifierType;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;

@Getter
@ToString
public class CustomAttributeAbility extends PetSkinAbility {
    private final @NotNull String attribute;
    private final @NotNull ModifierType modifierType;
    private final @NotNull Number amount;

    public CustomAttributeAbility(float chance,
                                  @NotNull String attribute,
                                  @NotNull ModifierType modifierType,
                                  @NotNull Number amount) {
        super(chance);
        this.attribute = attribute;
        this.modifierType = modifierType;
        this.amount = amount;
    }

    @Override
    public boolean isSimilar(@NotNull PetSkinAbility ability) {
        if (!(ability instanceof CustomAttributeAbility other)) return false;

        return this.attribute.equals(other.attribute);
    }
}
