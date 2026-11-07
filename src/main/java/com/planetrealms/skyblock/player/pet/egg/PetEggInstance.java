package com.planetrealms.skyblock.player.pet.egg;

import com.planetrealms.IF.gui.type.util.Gui;
import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import com.planetrealms.skyblock.entity.ModelEngineMob;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.player.pet.config.PetConfig;
import com.planetrealms.skyblock.player.pet.egg.entity.PetEggEntity;
import com.planetrealms.skyblock.player.pet.egg.gui.PetEggGUI;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.LocationDataParser;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Mob;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.atomic.AtomicBoolean;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@Getter
@Setter
public class PetEggInstance {
    private final @NotNull PlanetInstance planetInstance;
    private final @NotNull PetEgg petEgg;
    private final @NotNull Location location;
    private Mob mob;
    private ActiveModel activeModel;
    private final @NotNull PetEggHologram hologram;
    private final long spawnTimestamp = System.currentTimeMillis();
    private final @NotNull String modelId;
    private int crackStage = -1;
    @Getter(AccessLevel.NONE)
    private final AtomicBoolean opening = new AtomicBoolean();

    private PetEggInstance(@NotNull PlanetInstance planetInstance,
                           @NotNull PetEgg petEgg,
                           Mob mob,
                           ActiveModel activeModel,
                           @NotNull String modelId) {
        this.planetInstance = planetInstance;
        this.petEgg = petEgg;
        this.location = LocationDataParser.toBukkitLocation(petEgg.getLocationData());
        this.mob = mob;
        this.activeModel = activeModel;
        this.modelId = modelId;
        this.hologram = new PetEggHologram(this);
    }

    public static @NotNull PetEggInstance newInstance(@NotNull PlanetInstance planetInstance, @NotNull PetEgg petEgg) {
        final PetEggInstance petEggInstance = new PetEggInstance(
                planetInstance,
                petEgg,
                null,
                null,
                PetConfig.Egg.getTier(petEgg.getTierId()).modelId()
        );
        petEggInstance.spawnEntity();
        return petEggInstance;
    }

    public @NotNull PetEggTier getTier() {
        return PetConfig.Egg.getTier(this.petEgg.getTierId());
    }

    /**
     * Claim this active egg for either hatching or returning.
     * The CAS prevents overlapping GUI clicks from issuing multiple rewards.
     */
    public boolean tryBeginOpening() {
        return this.planetInstance.getSpawnedPetEggs().contains(this)
                && this.opening.compareAndSet(false, true);
    }

    public void resetOpening() {
        this.opening.set(false);
    }

    public void update() {
        this.hologram.update();
        Bukkit.getOnlinePlayers().stream()
                .map(player -> player.getOpenInventory().getTopInventory())
                .map(Gui::getGui)
                .filter(PetEggGUI.class::isInstance)
                .map(PetEggGUI.class::cast)
                .filter(gui -> gui.getPetEggInstance() == this)
                .forEach(petEggGUI ->
                        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ ->
                                petEggGUI.reload()
                        ))
                );
    }

    public void spawnEntity() {
        final Mob mob = PetEggEntity.spawnNew(LocationDataParser.toBukkitLocation(petEgg.getLocationData()));

        final ModeledEntity modeledEntity = ModelEngineAPI.createModeledEntity(mob);

        final int crackedIndex = this.getCrackStage();
        String eggModelId;
        if (crackedIndex == -1) {
            eggModelId = this.modelId;
        } else {
            var list = this.getTier().crackedModels();
            eggModelId = list.get(crackedIndex);
        }

        final ActiveModel activeModel = ModelEngineAPI.createActiveModel(eggModelId);
        modeledEntity.addModel(activeModel, true);

        this.mob = mob;
        this.activeModel = activeModel;
        this.hologram.show(PetEggHologram.POOL);
    }

    public void removeEntity() {
        this.mob.remove();
        this.hologram.kill();
        activeModel.getModeledEntity().destroy();
        ModelEngineMob.unregisterEntity(this.mob);
    }

    public void kill() {
        planetInstance.removePetEggInstance(this);
        this.removeEntity();
    }

    public void delete() {
        planetInstance.getPlanetData().removePetEgg(petEgg);
        this.kill();
    }

    public boolean isHatched() {
        return System.currentTimeMillis() >= this.petEgg.getHatchTimestamp();
    }
}