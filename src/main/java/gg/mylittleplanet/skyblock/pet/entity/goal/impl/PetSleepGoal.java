package gg.mylittleplanet.skyblock.pet.entity.goal.impl;

import com.destroystokyo.paper.entity.ai.Goal;
import com.destroystokyo.paper.entity.ai.GoalKey;
import com.destroystokyo.paper.entity.ai.GoalType;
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
    private boolean wasSleeping = false;
    private int lookAroundTimer = 0;
    private static final int LOOK_AROUND_DURATION = 60; // 3 seconds (60 ticks)
    private boolean isLookingAround = false;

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
        // Stop pathfinding when sleeping
        petInstance.getMob().getPathfinder().stopPathfinding();
        wasSleeping = true;
        isLookingAround = false;
    }

    @Override
    public void tick() {
        // Just maintain sleeping state - no movement while sleeping
        // This goal blocks movement by having high priority

        // When waking up phase is active, count down the look around timer
        if (isLookingAround) {
            lookAroundTimer--;
            if (lookAroundTimer <= 0) {
                // Transition to idle when look around finishes
                // FIXME remove?
//                animationHandler.playAnimation("idle", 0.5, 0.5, 1, false);
                isLookingAround = false;
            }
        }
    }

    @Override
    public void stop() {
        animationHandler.stopAnimation("sleeping");
        System.out.println("STOP SLEEPING");

        // When we stop sleeping, play the looking around animation
        // to create a more natural transition to being awake
        if (wasSleeping) {
            animationHandler.playAnimation("looking_around", 0, 0, 1.2, false);
            lookAroundTimer = LOOK_AROUND_DURATION;
            isLookingAround = true;
            wasSleeping = false;
        }
    }

    @Override
    public boolean shouldStayActive() {
        // Stay active during the normal sleeping condition OR during the looking around transition phase
        return this.shouldActivate() || isLookingAround;
    }

    @Override
    public @NotNull GoalKey<@NotNull Mob> getKey() {
        return GoalKey.of(Mob.class, new NamespacedKey(MLPSkyblock.INSTANCE, "pet_sleep_goal"));
    }

    @Override
    public @NotNull EnumSet<GoalType> getTypes() {
        return EnumSet.of(GoalType.MOVE, GoalType.LOOK); // Blocks movement and controls look behavior
    }

    private boolean isPlayerAFK(Player player) {
        return MLPSkyblock.INSTANCE.getPlayerAFKManager().isAFK(player.getUniqueId());
    }
}