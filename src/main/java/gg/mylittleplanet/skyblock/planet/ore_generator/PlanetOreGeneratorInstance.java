package gg.mylittleplanet.skyblock.planet.ore_generator;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.ore_generator.type.PlanetOreGeneratorType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.LocationDataParser;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Getter
public class PlanetOreGeneratorInstance {
    private final @NotNull PlanetInstance planetInstance;
    private final @NotNull PlanetOreGenerator planetOreGenerator;
    private final @NotNull PlanetOreGeneratorType planetOreGeneratorType;
    private final @NotNull Location location;

    private int timeRemaining;

    private PlanetOreGeneratorInstance(@NotNull PlanetInstance planetInstance,
                                       @NotNull PlanetOreGenerator planetOreGenerator) {
        this.planetInstance = planetInstance;
        this.planetOreGenerator = planetOreGenerator;
        this.planetOreGeneratorType = INSTANCE.getPlanetOreGeneratorTypeManager().getOrThrow(planetOreGenerator.getOreGeneratorTypeStr());
        this.location = LocationDataParser.toBukkitLocation(planetOreGenerator.getLocationData());
        this.timeRemaining = planetOreGenerator.getTimeRemaining();
    }

    public static @NotNull PlanetOreGeneratorInstance newInstance(@NotNull PlanetInstance planetInstance, @NotNull PlanetOreGenerator planetOreGenerator) {
        return new PlanetOreGeneratorInstance(planetInstance, planetOreGenerator);
    }

    public void update() {
        if (this.timeRemaining == 0) return;

        this.timeRemaining--;
        if (this.timeRemaining == 0)
            this.location.getBlock().setType(this.planetOreGeneratorType.material());
    }

    public void breakBlock(@NotNull MLPPlayer player) {
        if (this.timeRemaining != 0) return;

        INSTANCE.getTaskScheduler().schedule(Tasks.sync(
                INSTANCE,
                ctx -> this.location.getBlock().setType(this.planetOreGeneratorType.cooldownMaterial())
        ));

        this.timeRemaining = this.planetOreGeneratorType.getCooldown(this.planetInstance.getPlanetData(), player);
        this.location.getWorld().dropItemNaturally(
                this.location,
                new ItemStack(this.planetOreGeneratorType.dropMaterial())
        );
    }

    public void save() {
        this.planetOreGenerator.setTimeRemaining(this.timeRemaining);
        this.planetInstance.removeActiveOreGenerator(this);
    }

    public void remove() {
        this.save();
        this.planetInstance.getPlanetData().removeOreGenerator(this.planetOreGenerator);
    }
}
