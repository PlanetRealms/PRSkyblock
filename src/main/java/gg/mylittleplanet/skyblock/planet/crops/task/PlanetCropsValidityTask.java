package gg.mylittleplanet.skyblock.planet.crops.task;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.block.data.Ageable;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

public class PlanetCropsValidityTask extends AbstractTask {
    private final @NotNull PlanetInstance planetInstance;

    public PlanetCropsValidityTask(@NotNull JavaPlugin plugin, @NotNull PlanetInstance planetInstance) {
        super(plugin);
        this.planetInstance = planetInstance;
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .async(true)
                .interval(40L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        final PlanetData planetData = planetInstance.getPlanetData();

        System.out.println("ANY REMOVED = " +
                planetData.getCrops().removeIf(
                        locationData -> !(locationData.toBukkitLocation().getBlock().getBlockData() instanceof Ageable)
                )
        );
    }
}
