package gg.mylittleplanet.skyblock.ability.impl.kill_stacked;

import gg.mylittleplanet.skyblock.ability.BaseAbility;
import lombok.Getter;

@Getter
public class KillStackedAbility extends BaseAbility {
    private final int amount;

    public KillStackedAbility(float chance, int amount) {
        super(chance);
        this.amount = amount;
    }
}
