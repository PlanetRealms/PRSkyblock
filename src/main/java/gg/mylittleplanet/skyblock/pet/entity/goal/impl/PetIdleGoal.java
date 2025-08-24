package gg.mylittleplanet.skyblock.pet.entity.goal.impl;

import com.destroystokyo.paper.entity.ai.Goal;
import com.destroystokyo.paper.entity.ai.GoalKey;
import com.destroystokyo.paper.entity.ai.GoalType;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.pet.PlayerPetInstance;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Mob;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;

public class PetIdleGoal implements Goal<@NotNull Mob> {
    private final @NotNull PlayerPetInstance petInstance;

    public PetIdleGoal(@NotNull PlayerPetInstance petInstance) {
        this.petInstance = petInstance;
    }

    @Override
    public boolean shouldActivate() {
        // Always activate if owner is online and no other goals are active
        // This is the lowest priority goal, so it only runs when nothing else is happening
        return petInstance.getPlayer().getOnlinePlayer() != null;
    }

    @Override
    public void start() {
        playAnimation("idle");
    }

    @Override
    public void tick() {
        // Just maintain idle state - no special behavior needed
    }

    @Override
    public void stop() {
        stopAnimation("idle");
    }

    @Override
    public boolean shouldStayActive() {
        return this.shouldActivate();
    }

    @Override
    public @NotNull GoalKey<@NotNull Mob> getKey() {
        return GoalKey.of(Mob.class, new NamespacedKey(MLPSkyblock.INSTANCE, "pet_idle_goal"));
    }

    @Override
    public @NotNull EnumSet<GoalType> getTypes() {
        return EnumSet.noneOf(GoalType.class); // Doesn't interfere with any other goals
    }
    
    private void playAnimation(String animation) {
        // FIXME implement
    }
    
    private void stopAnimation(String animation) {
        // FIXME implement
    }
}