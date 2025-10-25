
package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.drop_to_inv;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class DropToInvAbility extends PetSkinAbility {
    private final @NotNull Type @NotNull [] types;

    public DropToInvAbility(float chance, @NotNull Type @NotNull [] types) {
        super(chance);
        this.types = types;
    }

    @Override
    public boolean isSimilar(@NotNull PetSkinAbility ability) {
        return ability instanceof DropToInvAbility;
    }

    public enum Type {
        BLOCK_DROPS,
        ENTITY_DROPS
    }
}
