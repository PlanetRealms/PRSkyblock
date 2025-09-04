package gg.mylittleplanet.skyblock.planet.crops.task;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfig;
import gg.mylittleplanet.skyblock.planet.crops.CropData;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PlanetCropsGrowthTask extends AbstractTask {
    public static final String TASK_ID = "crops_growth";

    private final @NotNull PlanetInstance planetInstance;

    public PlanetCropsGrowthTask(@NotNull JavaPlugin plugin, @NotNull PlanetInstance planetInstance) {
        super(plugin);
        this.planetInstance = planetInstance;
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .interval((long) planetInstance.getPlanetData().getCropsGrowthTickSpeed())
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        final PlanetData planetData = planetInstance.getPlanetData();
        final PlanetConfig planetConfig = planetData.getPlanetConfig();
        final float growthMultiplier = planetData.getCropsGrowthMultiplier();

        final Map<Block, Ageable> crops = List.copyOf(planetData.getCrops()).stream()
                .map(LocationData::toBukkitLocation)
                .map(Location::getBlock)
                .filter(block -> planetConfig.crops().containsKey(block.getType()))
                .filter(block -> block.getBlockData() instanceof Ageable)
                .filter(block -> {
                    final Ageable ageable = (Ageable) block.getBlockData();
                    return ageable.getAge() < ageable.getMaximumAge();
                })
                .collect(Collectors.toMap(
                        block -> block,
                        block -> (Ageable) block.getBlockData()
                ));

        for (Map.Entry<Block, Ageable> entry : crops.entrySet()) {
            final Block block = entry.getKey();
            final Ageable ageable = entry.getValue();
            final CropData cropData = planetData.getPlanetConfig().crops().get(block.getType());
            final float chance = cropData.growthChance();
            final float finalChance = chance * (growthMultiplier + 1);

            if (Math.random() <= finalChance) {
                ageable.setAge(ageable.getAge() + 1);
                block.setBlockData(ageable);
            }
        }
    }
}
