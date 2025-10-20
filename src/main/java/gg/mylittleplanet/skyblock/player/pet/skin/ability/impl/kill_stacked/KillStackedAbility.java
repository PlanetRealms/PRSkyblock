package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.kill_stacked;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class KillStackedAbility extends PetSkinAbility {
    private final int amount;

    public KillStackedAbility(float chance, int amount) {
        super(chance);
        this.amount = amount;
    }

    @Override
    public boolean isSimilar(@NotNull PetSkinAbility ability) {
        return ability instanceof KillStackedAbility;
    }
}
