package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.kill_stacked;

import gg.mylittleplanet.skyblock.planet.spawners.mobs.event.MobStackKillEvent;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class KillStackedAbilityContext extends PetSkinAbilityContext<KillStackedAbility> {
    private final @NotNull MobStackKillEvent event;
    private int mobsToKill;

    public KillStackedAbilityContext(@NotNull PlayerPetInstance petInstance, @NotNull MobStackKillEvent event) {
        super(KillStackedAbility.class, petInstance);
        this.event = event;
    }
}
