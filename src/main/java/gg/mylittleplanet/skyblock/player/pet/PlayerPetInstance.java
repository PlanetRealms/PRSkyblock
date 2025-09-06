package gg.mylittleplanet.skyblock.player.pet;

import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import gg.mylittleplanet.skyblock.player.pet.entity.PetEntity;
import gg.mylittleplanet.skyblock.player.pet.entity.goal.PetGoals;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Mob;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public class PlayerPetInstance {
    private final @NotNull Mob mob;
    private final @NotNull MLPPlayer player;
    private final @NotNull ActiveModel activeModel;
    private final @NotNull PlayerPet playerPet;

    public static @NotNull PlayerPetInstance newInstance(@NotNull MLPPlayer player, @NotNull PlayerPet pet) {
        final Mob mob = PetEntity.spawnNew(player.getOnlinePlayer());

        final ModeledEntity modeledEntity = ModelEngineAPI.createModeledEntity(mob);
        final ActiveModel activeModel = ModelEngineAPI.createActiveModel(pet.getTypeConfig().model());
        modeledEntity.addModel(activeModel, true);

        final PlayerPetInstance petInstance = new PlayerPetInstance(mob, player, activeModel, pet);

        PetGoals.removeAllGoals(petInstance);
        PetGoals.registerPetGoals(petInstance);

        activeModel.getAnimationHandler().playAnimation("wave", 0, 0, 1, false);

        player.getSpawnedPets().add(petInstance);

        return petInstance;
    }

    public void kill() {
        this.mob.remove();
        activeModel.getModeledEntity().destroy();
        player.getSpawnedPets().remove(this);
    }
}
