package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.cancel_damage;

import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.event.entity.EntityDamageEvent;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class CancelDamageAbilityContext extends PetSkinAbilityContext<CancelDamageAbility> {
    private final @NotNull EntityDamageEvent damageEvent;

    public CancelDamageAbilityContext(@NotNull PlayerPetInstance petInstance,
                                      @NotNull EntityDamageEvent damageEvent) {
        super(CancelDamageAbility.class, petInstance);
        this.damageEvent = damageEvent;
    }
}
