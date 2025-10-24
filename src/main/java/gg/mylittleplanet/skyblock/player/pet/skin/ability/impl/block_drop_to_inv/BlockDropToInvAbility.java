package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.block_drop_to_inv;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class BlockDropToInvAbility extends PetSkinAbility {
    public BlockDropToInvAbility(float chance) {
        super(chance);
    }

    @Override
    public boolean isSimilar(@NotNull PetSkinAbility ability) {
        return ability instanceof BlockDropToInvAbility;
    }
}
