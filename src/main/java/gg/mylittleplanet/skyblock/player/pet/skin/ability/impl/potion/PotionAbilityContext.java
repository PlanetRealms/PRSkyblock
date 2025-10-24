package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.potion;

import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.AppliedValueTracker;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Setter
@Getter
public class PotionAbilityContext extends PetSkinAbilityContext<PotionAbility> implements AppliedValueTracker<PotionAbility, PotionAbilityTask> {

    private final @NotNull Map<@NotNull PotionAbility, @NotNull List<PotionAbilityTask>> appliedValues = new HashMap<>();
    public PotionAbilityContext(@NotNull PlayerPetInstance petInstance) {
        super(PotionAbility.class, petInstance);
    }
}
