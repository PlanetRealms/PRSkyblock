package gg.mylittleplanet.skyblock.ability.impl.cancel_damage;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.event.entity.EntityDamageEvent;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class CancelDamageAbilityExecutionContext extends AbilityExecutionContext<CancelDamageAbility> {
    private final @NotNull EntityDamageEvent damageEvent;

    public CancelDamageAbilityExecutionContext(@NotNull EntityDamageEvent damageEvent) {
        super(CancelDamageAbility.class);
        this.damageEvent = damageEvent;
    }
}
