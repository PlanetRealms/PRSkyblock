package gg.mylittleplanet.skyblock.player.pet.egg;

import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import gg.mylittleplanet.skyblock.player.pet.config.PetConfig;
import gg.mylittleplanet.skyblock.player.pet.egg.entity.PetEggEntity;
import lombok.Getter;
import org.bukkit.entity.Mob;
import org.jetbrains.annotations.NotNull;

@Getter
public class PetEggInstance {
    private final @NotNull PetEgg petEgg;
    private final @NotNull Mob mob;
    private final @NotNull ActiveModel activeModel;
    private final @NotNull PetEggHologram hologram;

    private PetEggInstance(@NotNull PetEgg petEgg, @NotNull Mob mob, @NotNull ActiveModel activeModel) {
        this.petEgg = petEgg;
        this.mob = mob;
        this.activeModel = activeModel;
        this.hologram = new PetEggHologram(this);
    }

    public static @NotNull PetEggInstance newInstance(@NotNull PetEgg petEgg) {
        final Mob mob = PetEggEntity.spawnNew(petEgg.locationData().toBukkitLocation());

        final ModeledEntity modeledEntity = ModelEngineAPI.createModeledEntity(mob);
        final ActiveModel activeModel = ModelEngineAPI.createActiveModel(PetConfig.Egg.MODEL.getValue());
        modeledEntity.addModel(activeModel, true);

        return new PetEggInstance(petEgg, mob, activeModel);
    }

    public void update() {
        this.hologram.update();
    }

    public boolean isHatched() {
        return System.currentTimeMillis() >= this.petEgg.hatchTimestamp();
    }
}