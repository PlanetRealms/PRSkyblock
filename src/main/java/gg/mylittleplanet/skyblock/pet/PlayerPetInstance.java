package gg.mylittleplanet.skyblock.pet;

import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import gg.mylittleplanet.skyblock.pet.entity.PetEntity;
import gg.mylittleplanet.skyblock.pet.entity.goal.PetGoals;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Mob;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public class PlayerPetInstance {
    public static PlayerPetInstance TEST;

    private final @NotNull Mob mob;
    private final @NotNull MLPPlayer player;
    private final @NotNull ActiveModel activeModel;

    public static @NotNull PlayerPetInstance newInstance(@NotNull MLPPlayer player) {
        final Mob mob = PetEntity.spawnNew(player.getOnlinePlayer());

        final ModeledEntity modeledEntity = ModelEngineAPI.createModeledEntity(mob);
        final ActiveModel activeModel = ModelEngineAPI.createActiveModel("alien");
        modeledEntity.addModel(activeModel, true);

       // activeModel.getAnimationHandler().setDefaultProperty(new AnimationHandler.DefaultProperty(ModelState.IDLE, null, 0, 0, 1));
     //   activeModel.getAnimationHandler().setDefaultProperty(new AnimationHandler.DefaultProperty(ModelState.SPAWN, null, 0, 0, 1));
     //   activeModel.getAnimationHandler().setDefaultProperty(new AnimationHandler.DefaultProperty(ModelState.WALK, null, 0, 0, 1));

        final PlayerPetInstance petInstance = new PlayerPetInstance(mob, player, activeModel);

        PetGoals.removeAllGoals(petInstance);
        PetGoals.registerPetGoals(petInstance);

        activeModel.getAnimationHandler().playAnimation("wave", 0, 0, 1, false);

//        MLPSkyblock.INSTANCE.getTaskScheduler().schedule(Tasks.timer(MLPSkyblock.INSTANCE, 5, 5, ctx -> {
//            System.out.println("RUNNING = " + Bukkit.getServer().getMobGoals().getRunningGoals(mob) + " | " + activeModel.getAnimationHandler().getAnimations());
//        }));

        TEST = petInstance;
        return petInstance;
    }
}
