package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.cancel_damage;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import org.bukkit.event.entity.EntityDamageEvent;
import org.jetbrains.annotations.NotNull;

@Getter
public class CancelDamageAbility extends PetSkinAbility {
    private final @NotNull EntityDamageEvent.DamageCause damageCause;

    public CancelDamageAbility(float chance, @NotNull EntityDamageEvent.DamageCause damageCause) {
        super(chance);

        this.damageCause = damageCause;
    }

    @Override
    public boolean isSimilar(@NotNull PetSkinAbility other) {
        if (!(other instanceof CancelDamageAbility otherSmelt)) return false;
        return this.damageCause == otherSmelt.damageCause;
    }
}
