package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.attribute;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import lombok.ToString;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.jetbrains.annotations.NotNull;

// FIXME needs a comparable but also a method to differentiate between different attributes
//  (if they match and should even check for better or they are different and both should apply)
@Getter
@ToString
public class AttributeAbility extends PetSkinAbility {
    private final @NotNull Attribute attribute;
    private final @NotNull AttributeModifier.Operation operation;
    private final float amount;

    public AttributeAbility(float chance,
                            @NotNull Attribute attribute,
                            @NotNull AttributeModifier.Operation operation,
                            float amount) {
        super(chance);
        this.attribute = attribute;
        this.operation = operation;
        this.amount = amount;
    }

    @Override
    public boolean isSimilar(@NotNull PetSkinAbility ability) {
        if (!(ability instanceof AttributeAbility other)) return false;

        return this.attribute.equals(other.attribute);
    }
}
