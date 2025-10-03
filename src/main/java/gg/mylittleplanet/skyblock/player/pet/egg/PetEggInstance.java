package gg.mylittleplanet.skyblock.player.pet.egg;

import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import gg.mylittleplanet.skyblock.entity.ModelEngineMob;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.player.pet.config.PetConfig;
import gg.mylittleplanet.skyblock.player.pet.egg.entity.PetEggEntity;
import gg.mylittleplanet.skyblock.player.pet.egg.gui.PetEggGUI;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Mob;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ThreadLocalRandom;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Getter
public class PetEggInstance {
    private final @NotNull PlanetInstance planetInstance;
    private final @NotNull PetEgg petEgg;
    private final @NotNull Location location;
    // FIXME stop damage for all mobs this type!!
    private final @NotNull Mob mob;
    private final @NotNull ActiveModel activeModel;
    private final @NotNull PetEggHologram hologram;
    private boolean killed = false;

    private PetEggInstance(@NotNull PlanetInstance planetInstance,
                           @NotNull PetEgg petEgg,
                           @NotNull Mob mob,
                           @NotNull ActiveModel activeModel) {
        this.planetInstance = planetInstance;
        this.petEgg = petEgg;
        this.location = petEgg.locationData().toBukkitLocation();
        this.mob = mob;
        this.activeModel = activeModel;
        this.hologram = new PetEggHologram(this);
    }

    public static @NotNull PetEggInstance newInstance(@NotNull PlanetInstance planetInstance, @NotNull PetEgg petEgg) {
        final Mob mob = PetEggEntity.spawnNew(petEgg.locationData().toBukkitLocation());

        final ModeledEntity modeledEntity = ModelEngineAPI.createModeledEntity(mob);
        final ActiveModel activeModel = ModelEngineAPI.createActiveModel(getRandomEggModelId());
        modeledEntity.addModel(activeModel, true);

        return new PetEggInstance(planetInstance, petEgg, mob, activeModel);
    }

    public static @NotNull String getRandomEggModelId() {
        final var models = PetConfig.Egg.MODELS.get();
        if (models.isEmpty())
            throw new IllegalStateException("No pet egg models configured");
        return models.get(ThreadLocalRandom.current().nextInt(models.size()));
    }

    public void update() {
        this.hologram.update();
        Bukkit.getOnlinePlayers().stream()
                .map(player -> player.getOpenInventory().getTopInventory())
                .filter(inv -> inv.getHolder() instanceof PetEggGUI)
                .map(inv -> (PetEggGUI) inv.getHolder())
                .forEach(petEggGUI ->
                        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                                petEggGUI.reload()
                        ))
                );
    }

    public void kill() {
        this.killed = true;
        this.mob.remove();
        this.hologram.kill();
        activeModel.getModeledEntity().destroy();
        planetInstance.getSpawnedPetEggs().remove(this);
        ModelEngineMob.unregisterEntity(this.mob);
    }

    public void remove() {
        this.kill();
        planetInstance.getPlanetData().getPetEggs().remove(petEgg);
    }

    public boolean isHatched() {
        return System.currentTimeMillis() >= this.petEgg.hatchTimestamp();
    }
}