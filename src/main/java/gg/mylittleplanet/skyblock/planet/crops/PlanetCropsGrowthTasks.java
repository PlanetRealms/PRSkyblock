package gg.mylittleplanet.skyblock.planet.crops;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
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

import java.util.Map;
import java.util.stream.Collectors;

// FIXME this needs to be scheduled somewhere
public class PlanetCropsGrowthTasks extends AbstractTask {
    private final @NotNull PlanetInstance planetInstance;

    public PlanetCropsGrowthTasks(@NotNull JavaPlugin plugin, @NotNull PlanetInstance planetInstance) {
        super(plugin);
        this.planetInstance = planetInstance;
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .interval((long) planetInstance.getPlanetData().getCropsGrowthTickSpeed())
                .timeUnit(CustomTimeUnit.TICKS)
                .continueCondition(() -> MLPSkyblock.INSTANCE.getPlanetManager().has(planetInstance.getPlanetId()))
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        final PlanetData planetData = planetInstance.getPlanetData();
        final float growthChance = planetData.getCropsGrowthChance();

        final Map<Block, Ageable> crops = planetData.getCrops().stream()
                .map(LocationData::toBukkitLocation)
                .map(Location::getBlock)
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

            if (Math.random() <= growthChance) {
                ageable.setAge(ageable.getAge() + 1);
                block.setBlockData(ageable);
            }
        }
    }

//    private void removeInvalidCrops(PlanetData planetData) {
//        planetData.getCrops().removeIf(
//                locationData -> !(locationData.toBukkitLocation().getBlock() instanceof Ageable ageable)
//        );
//    }
}
