package gg.mylittleplanet.skyblock.pet.entity.goal.impl;

import com.destroystokyo.paper.entity.ai.Goal;
import com.destroystokyo.paper.entity.ai.GoalKey;
import com.destroystokyo.paper.entity.ai.GoalType;
import com.ticxo.modelengine.api.animation.BlueprintAnimation;
import com.ticxo.modelengine.api.animation.handler.AnimationHandler;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.pet.PlayerPetInstance;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;

public class PetSleepGoal implements Goal<@NotNull Mob> {
    private final @NotNull PlayerPetInstance petInstance;
    private final @NotNull AnimationHandler animationHandler;

    public PetSleepGoal(@NotNull PlayerPetInstance petInstance) {
        this.petInstance = petInstance;
        this.animationHandler = petInstance.getActiveModel().getAnimationHandler();
    }

    @Override
    public boolean shouldActivate() {
        final Player owner = petInstance.getPlayer().getOnlinePlayer();
        // Only sleep if owner is online but AFK
        return owner != null && this.isPlayerAFK(owner);
    }

    @Override
    public void start() {
        animationHandler.playAnimation("sleeping", 0, 0, 1, false);
                //.setForceLoopMode(BlueprintAnimation.LoopMode.LOOP);
        // Stop pathfinding when sleeping
        petInstance.getMob().getPathfinder().stopPathfinding();
    }

    @Override
    public void tick() {
        // Just maintain sleeping state - no movement while sleeping
        // This goal blocks movement by having high priority
    }

    @Override
    public void stop() {
        animationHandler.stopAnimation("sleeping");
    }

    @Override
    public boolean shouldStayActive() {
        return this.shouldActivate();
    }

    @Override
    public @NotNull GoalKey<@NotNull Mob> getKey() {
        return GoalKey.of(Mob.class, new NamespacedKey(MLPSkyblock.INSTANCE, "pet_sleep_goal"));
    }

    @Override
    public @NotNull EnumSet<GoalType> getTypes() {
        return EnumSet.of(GoalType.MOVE); // Blocks movement
    }
    
    // Placeholder AFK detection method - implement based on your AFK tracking system
    private boolean isPlayerAFK(Player player) {
        // FIXME implement
        // Example: Check last movement time, last command time, etc.
        return false;
    }
}