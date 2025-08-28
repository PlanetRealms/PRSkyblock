package gg.mylittleplanet.skyblock.pet.egg;

import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import gg.mylittleplanet.skyblock.pet.egg.entity.PetEggEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Mob;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public class PetEggInstance {
    private final @NotNull Mob mob;
    private final @NotNull ActiveModel activeModel;

    public static @NotNull PetEggInstance newInstance(@NotNull PetEgg petEgg) {
        final Mob mob = PetEggEntity.spawnNew(petEgg.locationData().toBukkitLocation());

        final ModeledEntity modeledEntity = ModelEngineAPI.createModeledEntity(mob);
        final ActiveModel activeModel = ModelEngineAPI.createActiveModel("alien");
        modeledEntity.addModel(activeModel, true);

        return new PetEggInstance(mob, activeModel);
    }
}
