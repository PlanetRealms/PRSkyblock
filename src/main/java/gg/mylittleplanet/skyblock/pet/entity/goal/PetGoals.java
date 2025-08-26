package gg.mylittleplanet.skyblock.pet.entity.goal;

import com.destroystokyo.paper.entity.ai.MobGoals;
import gg.mylittleplanet.skyblock.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.pet.entity.goal.impl.*;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.entity.Mob;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class PetGoals {
    
    /**
     * Registers all pet goals to the given mob with proper priorities
     * @param petInstance The pet instance containing the mob and owner
     */
    public static void registerPetGoals(@NotNull PlayerPetInstance petInstance) {
        final Mob mob = petInstance.getMob();
        final MobGoals mobGoals = Bukkit.getServer().getMobGoals();
        
        final PetFollowPlayerGoal followGoal = new PetFollowPlayerGoal(petInstance, 0.5, 1, 25.0f);
        final PetSleepGoal sleepGoal = new PetSleepGoal(petInstance);
        final PetWaveGoal waveGoal = new PetWaveGoal(petInstance, 5.0, 24);
        final PetLookAroundGoal lookGoal = new PetLookAroundGoal(petInstance);
        final PetIdleGoal idleGoal = new PetIdleGoal(petInstance);

        mobGoals.addGoal(mob, 0, followGoal);
        mobGoals.addGoal(mob, 1, sleepGoal);
        // not used because it was not working correctly and being buggy
       // mobGoals.addGoal(mob, 2, waveGoal);
        mobGoals.addGoal(mob, 3, lookGoal);
        mobGoals.addGoal(mob, 4, idleGoal);
    }

    public void removeAllGoals(@NotNull PlayerPetInstance petInstance) {
        final Mob mob = petInstance.getMob();
        final MobGoals mobGoals = Bukkit.getServer().getMobGoals();
        mobGoals.removeAllGoals(mob);
    }

    /**
     * Checks if the entity is in water
     * @param mob The mob to check
     * @return true if the mob is in water
     */
    public static boolean isEntityInWater(@NotNull Mob mob) {
        return mob.isInWater() ||
                (mob.getLocation().getBlock().isLiquid() &&
                        mob.getLocation().getBlock().getType().name().contains("WATER"));
    }
}