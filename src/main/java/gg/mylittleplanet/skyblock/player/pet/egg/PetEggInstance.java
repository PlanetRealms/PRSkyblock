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
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Mob;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ThreadLocalRandom;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Getter
@Setter
public class PetEggInstance {
    private final @NotNull PlanetInstance planetInstance;
    private final @NotNull PetEgg petEgg;
    private final @NotNull Location location;
    private final @NotNull Mob mob;
    private final @NotNull ActiveModel activeModel;
    private final @NotNull PetEggHologram hologram;
    private final long spawnTimestamp = System.currentTimeMillis();
    private final @NotNull String modelId;
    private int crackStage = -1;

    private PetEggInstance(@NotNull PlanetInstance planetInstance,
                           @NotNull PetEgg petEgg,
                           @NotNull Mob mob,
                           @NotNull ActiveModel activeModel,
                           @NotNull String modelId) {
        this.planetInstance = planetInstance;
        this.petEgg = petEgg;
        this.location = petEgg.getLocationData().toBukkitLocation();
        this.mob = mob;
        this.activeModel = activeModel;
        this.modelId = modelId;
        this.hologram = new PetEggHologram(this);
    }

    public static @NotNull PetEggInstance newInstance(@NotNull PlanetInstance planetInstance, @NotNull PetEgg petEgg) {
        final Mob mob = PetEggEntity.spawnNew(petEgg.getLocationData().toBukkitLocation());

        final ModeledEntity modeledEntity = ModelEngineAPI.createModeledEntity(mob);
        final String modelId = getRandomEggModelId();
        final ActiveModel activeModel = ModelEngineAPI.createActiveModel(modelId);
        modeledEntity.addModel(activeModel, true);

        return new PetEggInstance(planetInstance, petEgg, mob, activeModel, modelId);
    }

    public static @NotNull String getRandomEggModelId() {
        final var models = PetConfig.Egg.MODELS.get();
        if (models.isEmpty())
            throw new IllegalStateException("No pet egg models configured");
        return models.keySet().toArray(String[]::new)[ThreadLocalRandom.current().nextInt(models.size())];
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

    public void removeMob() {
        this.mob.remove();
        this.hologram.kill();
        activeModel.getModeledEntity().destroy();
        ModelEngineMob.unregisterEntity(this.mob);
    }

    public void kill() {
        this.removeMob();
        planetInstance.getSpawnedPetEggs().remove(this);
    }

    public void remove() {
        this.kill();
        planetInstance.getPlanetData().getPetEggs().remove(petEgg);
    }

    public boolean isHatched() {
        return System.currentTimeMillis() >= this.petEgg.getHatchTimestamp();
    }
}