package gg.mylittleplanet.skyblock.planet.crops.task;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfig;
import gg.mylittleplanet.skyblock.planet.crops.CropData;
import gg.mylittleplanet.skyblock.planet.crops.CropManager;
import gg.mylittleplanet.skyblock.planet.crops.CustomCrop;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.event.PlanetCropGrowEvent;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.Location;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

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
                .interval((long) planetInstance.getPlanetData().getUpgrades().getCropsGrowthTickSpeed())
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        final PlanetData planetData = planetInstance.getPlanetData();
        final PlanetConfig planetConfig = planetData.getPlanetConfig();
        final float growthMultiplier = planetData.getUpgrades().getCropsGrowthMultiplier();

        final Set<CustomCrop> crops = List.copyOf(planetData.getCrops()).stream()
                .map(LocationData::toBukkitLocation)
                .map(Location::getBlock)
                .filter(block -> planetConfig.crops().containsKey(block.getType()))
                .map(block -> CropManager.fromBlock(this.planetInstance, block))
                .filter(Objects::nonNull)
                .filter(crop -> crop.getAge() < crop.getMaximumAge())
                .collect(Collectors.toSet());

        // FIXME this is incorrect!!! It should be applied per player after he breaks the previous crop
        final double booster = this.planetInstance.getWorldInstance()
                .getBukkitWorld()
                .getPlayers()
                .stream()
                .map(player -> INSTANCE.getPlayerManager().getFromCache(player.getUniqueId()))
                .mapToDouble(player -> player.getAttributes().getCropTimeBonus().getValue().getFinalAmount())
                .sum();

        for (CustomCrop entry : crops) {
            final CropData cropData = planetData.getPlanetConfig().crops().get(entry.getType());
            final float chance = cropData.growthChance() / 100;
            final double finalChance = chance * (growthMultiplier + 1) * (booster + 1);

            if (Math.random() <= finalChance && new PlanetCropGrowEvent(this.planetInstance, entry).callEvent())
                entry.setAge(entry.getAge() + 1);
        }
    }
}
