package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.double_loot;

import gg.mylittleplanet.skyblock.utils.NMSUtils;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class DoubleOreAbilityTask extends AbstractTask {
    private final @NotNull Set<@NotNull Block> blocks;
    private final @NotNull Map<@NotNull Location, @NotNull Material> materialMap;
    private final @NotNull Player player;
    private final int amount;

    public DoubleOreAbilityTask(@NotNull Player player, @NotNull Set<@NotNull Block> blocksToBreak, int amount) {
        super(INSTANCE);

        this.blocks = blocksToBreak;
        this.materialMap = this.blocks.stream().collect(Collectors.toMap(Block::getLocation, Block::getType));
        this.player = player;
        this.amount = amount;
    }

    public DoubleOreAbilityTask(@NotNull DoubleOreAbility ability, @NotNull DoubleOreAbilityContext context) {
        this(context.getEvent().getPlayer(), Set.of(context.getEvent().getBlock()), ability.getAmount());
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .initialDelay(1L)
                .interval(2L)
                .repetitions((long) amount)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext context) {
        this.resetBlocks();
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> this.breakBlocks()));
    }

    private void resetBlocks() {
        for (Block block : this.blocks) {
            block.setMetadata("blockbreakevent-ignore", new FixedMetadataValue(INSTANCE, true));
            block.setType(this.materialMap.get(block.getLocation()));
        }
    }

    private void breakBlocks() {
        for (Block block : this.blocks) {
            NMSUtils.destroyBlock(this.player, block, true);
            block.removeMetadata("blockbreakevent-ignore", INSTANCE);
        }
    }
}
