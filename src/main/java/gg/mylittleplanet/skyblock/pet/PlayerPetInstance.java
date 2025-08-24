package gg.mylittleplanet.skyblock.pet;

import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.pet.entity.PetEntity;
import gg.mylittleplanet.skyblock.pet.entity.goal.PetGoals;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Mob;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public class PlayerPetInstance {
    private final @NotNull Mob mob;
    private final @NotNull MLPPlayer player;
    private final @NotNull ActiveModel activeModel;

    public static @NotNull PlayerPetInstance newInstance(@NotNull MLPPlayer player) {
        final Mob mob = PetEntity.spawnNew(player.getOnlinePlayer().getLocation());

        final ModeledEntity modeledEntity = ModelEngineAPI.createModeledEntity(mob);
        // mob.setInvisible(true);

        final ActiveModel activeModel = ModelEngineAPI.createActiveModel("alien");
        modeledEntity.addModel(activeModel, true);

        System.out.println("ANIMATIONS = " + ModelEngineAPI.createActiveModel("alien").getAnimationHandler().getAnimations());

        final PlayerPetInstance petInstance = new PlayerPetInstance(mob, player, activeModel);

        PetGoals.registerPetGoals(petInstance);

        System.out.println("GOALS = " + Bukkit.getServer().getMobGoals().getAllGoals(mob));

        MLPSkyblock.INSTANCE.getTaskScheduler().schedule(Tasks.timer(MLPSkyblock.INSTANCE, 1, 1, ctx ->
                System.out.println("RUNNING = " + Bukkit.getServer().getMobGoals().getRunningGoals(mob))
        ));

        return petInstance;
    }
}
