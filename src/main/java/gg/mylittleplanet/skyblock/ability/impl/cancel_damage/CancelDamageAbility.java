package gg.mylittleplanet.skyblock.ability.impl.cancel_damage;

import gg.mylittleplanet.skyblock.ability.BaseAbility;
import lombok.Getter;
import org.bukkit.event.entity.EntityDamageEvent;
import org.jetbrains.annotations.NotNull;

// FIXME remake to CANCEL_EVENT
@Getter
public class CancelDamageAbility extends BaseAbility {
    private final @NotNull EntityDamageEvent.DamageCause damageCause;

    public CancelDamageAbility(float chance, @NotNull EntityDamageEvent.DamageCause damageCause) {
        super(chance);
        this.damageCause = damageCause;
    }

    @Override
    public boolean isSameAs(@NotNull BaseAbility other) {
        if (!(other instanceof CancelDamageAbility otherSmelt)) return false;
        return this.damageCause == otherSmelt.damageCause;
    }
}
