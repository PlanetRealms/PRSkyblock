package gg.mylittleplanet.skyblock.ability.impl.crop_trampling;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.event.player.PlayerInteractEvent;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class CropTramplingAbilityExecutionContext extends AbilityExecutionContext<CropTramplingAbility> {
    private final @NotNull PlayerInteractEvent event;

    public CropTramplingAbilityExecutionContext(@NotNull PlayerInteractEvent event) {
        super(CropTramplingAbility.class);
        this.event = event;
    }
}
