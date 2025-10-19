package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.kill_stacked;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class KillStackedAbility extends PetSkinAbility implements Comparable<KillStackedAbility> {
    private final int amount;

    public KillStackedAbility(float chance, int amount) {
        super(chance);
        this.amount = amount;
    }

    @Override
    public int compareTo(@NotNull KillStackedAbility o) {
        return Integer.compare(this.amount, o.amount);
    }
}
