
package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.drop_to_inv;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class DropToInvAbility extends PetSkinAbility {
    private final @NotNull Type type;

    public DropToInvAbility(float chance, @NotNull Type type) {
        super(chance);
        this.type = type;
    }

    @Override
    public boolean isSimilar(@NotNull PetSkinAbility other) {
        if (!(other instanceof DropToInvAbility otherDrop)) return false;
        return this.type == otherDrop.type;
    }

    public enum Type {
        BLOCK_DROPS,
        ENTITY_DROPS
    }
}
