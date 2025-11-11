package gg.mylittleplanet.skyblock.ability.impl.cancel_damage;

import gg.mylittleplanet.skyblock.ability.AbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.event.entity.EntityDamageEvent;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class CancelDamageAbilityContext extends AbilityContext<CancelDamageAbility> {
    private final @NotNull EntityDamageEvent damageEvent;

    public CancelDamageAbilityContext(@NotNull EntityDamageEvent damageEvent) {
        super(CancelDamageAbility.class);
        this.damageEvent = damageEvent;
    }
}
