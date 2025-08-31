package gg.mylittleplanet.skyblock.planet.generator;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.skyblock.planet.generator.type.PlanetOreGeneratorType;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Getter
@Entity
@RequiredArgsConstructor
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class PlanetOreGenerator {
    private @NotNull LocationData locationData;
    private @NotNull String oreGeneratorTypeStr;

    public @NotNull PlanetOreGeneratorType getOreGeneratorType() {
        return INSTANCE.getPlanetOreGeneratorTypeManager().getOrThrow(this.oreGeneratorTypeStr);
    }

    private int timeRemaining;

    public void update() {
        if (this.timeRemaining == 0) return;

        this.timeRemaining--;
        if (this.timeRemaining == 0) {
            final PlanetOreGeneratorType type = this.getOreGeneratorType();

            this.locationData.toBukkitLocation().getBlock().setType(type.material());
        }
    }

    public void breakBlock() {
        if (this.timeRemaining != 0) return;

        final PlanetOreGeneratorType type = this.getOreGeneratorType();
        final Location location = this.locationData.toBukkitLocation();

        INSTANCE.getTaskScheduler().schedule(Tasks.sync(
                INSTANCE,
                ctx -> location.getBlock().setType(type.cooldownMaterial())
        ));

        this.timeRemaining = type.cooldown();

        location.getWorld().dropItemNaturally(location, new ItemStack(type.dropMaterial()));
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        PlanetOreGenerator that = (PlanetOreGenerator) object;
        return Objects.equals(locationData, that.locationData)
                && Objects.equals(oreGeneratorTypeStr, that.oreGeneratorTypeStr);
    }

    @Override
    public int hashCode() {
        return Objects.hash(locationData, oreGeneratorTypeStr);
    }
}
