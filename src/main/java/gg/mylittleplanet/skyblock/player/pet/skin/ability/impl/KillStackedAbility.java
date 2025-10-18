package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class KillStackedAbility extends PetSkinAbility<KillStackedAbility> {
    private final int amount;

    public KillStackedAbility(float chance, int amount) {
        super(chance);
        this.amount = amount;
    }

    @Override
    public boolean isBetterThan(@NotNull KillStackedAbility otherAbility) {
        return amount > otherAbility.amount;
    }
}
