package gg.mylittleplanet.skyblock.ability.impl.custom_attribute;

import gg.mylittleplanet.commons.modifier.ModifierType;
import gg.mylittleplanet.skyblock.ability.Ability;
import lombok.Getter;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;

@Getter
@ToString
public class CustomAttributeAbility extends Ability {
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
    public boolean isSameAs(@NotNull Ability ability) {
        if (!(ability instanceof CustomAttributeAbility other)) return false;

        return this.attribute.equals(other.attribute);
    }
}
