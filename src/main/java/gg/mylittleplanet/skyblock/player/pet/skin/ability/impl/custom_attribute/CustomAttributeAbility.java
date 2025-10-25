package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_attribute;

import gg.mylittleplanet.skyblock.player.PlayerAttribute;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;

@Getter
@ToString
public class CustomAttributeAbility extends PetSkinAbility {
    private final @NotNull PlayerAttribute attribute;
    private final @NotNull PlayerAttribute.Operation operation;
    private final @NotNull Number amount;

    public CustomAttributeAbility(float chance,
                                  @NotNull PlayerAttribute attribute,
                                  @NotNull PlayerAttribute.Operation operation,
                                  @NotNull Number amount) {
        super(chance);
        this.attribute = attribute;
        this.operation = operation;
        this.amount = amount;
    }

    @Override
    public boolean isSimilar(@NotNull PetSkinAbility ability) {
        if (!(ability instanceof CustomAttributeAbility other)) return false;

        return this.attribute.equals(other.attribute);
    }
}
