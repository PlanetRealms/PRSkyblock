package gg.mylittleplanet.skyblock.pet.entity.goal;

import com.destroystokyo.paper.entity.ai.MobGoals;
import gg.mylittleplanet.skyblock.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.pet.entity.goal.impl.*;
import org.bukkit.Bukkit;
import org.bukkit.entity.Mob;
import org.jetbrains.annotations.NotNull;

public class PetGoalManager {
    
    /**
     * Registers all pet goals to the given mob with proper priorities
     * @param petInstance The pet instance containing the mob and owner
     */
    public void registerPetGoals(@NotNull PlayerPetInstance petInstance) {
        final Mob mob = petInstance.getMob();
        final MobGoals mobGoals = Bukkit.getServer().getMobGoals();

        // Clear existing goals first
        mobGoals.removeAllGoals(mob);
        
        // Priority 1: Follow Player (highest priority)
        final PetFollowPlayerGoal followGoal = new PetFollowPlayerGoal(petInstance, 0.25, 0.4, 20.0f);
        // Priority 2: Sleep when owner is AFK
        final PetSleepGoal sleepGoal = new PetSleepGoal(petInstance);
        // Priority 3: Wave at nearby players
        final PetWaveGoal waveGoal = new PetWaveGoal(petInstance, 5.0, 60);
        // Priority 4: Look around randomly
        final PetLookAroundGoal lookGoal = new PetLookAroundGoal(petInstance);
        // Priority 5: Default idle animation (lowest priority)
        final PetIdleGoal idleGoal = new PetIdleGoal(petInstance);

        mobGoals.addGoal(mob, 1, followGoal);
        mobGoals.addGoal(mob, 2, sleepGoal);
        mobGoals.addGoal(mob, 3, waveGoal);
        mobGoals.addGoal(mob, 4, lookGoal);
        mobGoals.addGoal(mob, 5, idleGoal);
    }
}