package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.kill_stacked;

import gg.mylittleplanet.skyblock.planet.spawners.mobs.event.StackableMobKillEvent;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class KillStackedAbilityContext extends PetSkinAbilityContext<KillStackedAbility> {
    private final @NotNull StackableMobKillEvent event;
    private int mobsToKill;

    public KillStackedAbilityContext(@NotNull PlayerPetInstance petInstance, @NotNull StackableMobKillEvent event) {
        super(KillStackedAbility.class, petInstance);
        this.event = event;
    }
}
