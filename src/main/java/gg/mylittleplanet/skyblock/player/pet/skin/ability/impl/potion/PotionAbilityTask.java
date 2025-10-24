package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.potion;

import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Getter
@Setter
public class PotionAbilityTask extends AbstractTask {

    private final @NotNull Player player;
    private final @NotNull PotionAbility ability;
    private boolean active;

    public PotionAbilityTask(@NotNull Player player, @NotNull PotionAbility ability) {
        super(INSTANCE);
        this.player = player;
        this.ability = ability;
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .timeUnit(CustomTimeUnit.SECONDS)
                .interval(3L)
                .continueCondition(() -> this.active)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        this.player.addPotionEffect(new PotionEffect(this.ability.getEffectType(), 100, this.ability.getAmplifier()));
    }
}
