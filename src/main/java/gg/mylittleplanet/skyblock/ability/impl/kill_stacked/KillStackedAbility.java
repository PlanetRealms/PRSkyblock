package gg.mylittleplanet.skyblock.ability.impl.kill_stacked;

import gg.mylittleplanet.skyblock.ability.Ability;
import lombok.Getter;

@Getter
public class KillStackedAbility extends Ability {
    private final int amount;

    public KillStackedAbility(float chance, int amount) {
        super(chance);
        this.amount = amount;
    }
}
