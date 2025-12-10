package gg.mylittleplanet.skyblock.planet.ore_generator;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.ore_generator.type.PlanetOreGeneratorType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.task.Tasks;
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
        this.location = planetOreGenerator.getLocationData().toBukkitLocation();
        this.timeRemaining = planetOreGenerator.getTimeRemaining();
    }

    /**
     * Create a new instance of an ore generator.
     * @param planetInstance Planet instance
     * @param planetOreGenerator Ore generator data
     * @return Ore generator instance
     */
    public static @NotNull PlanetOreGeneratorInstance newInstance(@NotNull PlanetInstance planetInstance, @NotNull PlanetOreGenerator planetOreGenerator) {
        return new PlanetOreGeneratorInstance(planetInstance, planetOreGenerator);
    }

    /**
     * Updates the state of this generator.
     * If the timer hits 0, it'll reset the block.
     */
    public void update() {
        if (this.timeRemaining == 0) return;

        this.timeRemaining--;
        if (this.timeRemaining == 0)
            this.location.getBlock().setType(this.planetOreGeneratorType.material());
    }

    /**
     * Break the block of this generator.
     * It'll change the material to a cooldown one, and drop its specified material, unless it's already on cooldown.
     * @param player Player who broke it.
     */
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

    /**
     * Save the data of this generator and remove the instance from the planet instance.
     * Please note that this does not remove it from the planet data, use #remove for that.
     */
    public void save() {
        this.planetOreGenerator.setTimeRemaining(this.timeRemaining);
        this.planetInstance.getActiveOreGenerators().remove(this);
    }

    /**
     * Remove this generator from the planet data.
     */
    public void remove() {
        this.save();
        this.planetInstance.getPlanetData().getOreGenerators().remove(this.planetOreGenerator);
    }
}
