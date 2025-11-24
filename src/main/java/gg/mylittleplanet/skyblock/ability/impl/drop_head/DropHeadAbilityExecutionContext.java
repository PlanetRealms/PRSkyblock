package gg.mylittleplanet.skyblock.ability.impl.drop_head;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class DropHeadAbilityExecutionContext extends AbilityExecutionContext<DropHeadAbility> {
    private final @NotNull Entity entity;

    public DropHeadAbilityExecutionContext(@NotNull Entity entity) {
        super(DropHeadAbility.class);
        this.entity = entity;
    }
}
