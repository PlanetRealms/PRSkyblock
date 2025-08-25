package gg.mylittleplanet.skyblock.pet.entity.goal.impl;

import com.destroystokyo.paper.entity.ai.Goal;
import com.destroystokyo.paper.entity.ai.GoalKey;
import com.destroystokyo.paper.entity.ai.GoalType;
import com.ticxo.modelengine.api.animation.handler.AnimationHandler;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.pet.PlayerPetInstance;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;
import java.util.Random;

public class PetIdleGoal implements Goal<@NotNull Mob> {
    private final @NotNull PlayerPetInstance petInstance;
    private final @NotNull AnimationHandler animationHandler;
    private final Random random = new Random();

    private boolean isMoving = false;
    private int movementCooldown = 0;
    private int movementDuration = 0;
    private static final double MAX_WANDER_DISTANCE = 5.0;
    private static final double MOVEMENT_SPEED = 0.5;

    public PetIdleGoal(@NotNull PlayerPetInstance petInstance) {
        this.petInstance = petInstance;
        this.animationHandler = petInstance.getActiveModel().getAnimationHandler();
    }

    @Override
    public boolean shouldActivate() {
        // Activate if owner is online and no other goals are active
        return petInstance.getPlayer().getOnlinePlayer() != null;
    }

    @Override
    public void start() {
        animationHandler.playAnimation("idle", 0, 0, 1, false);
        // Initialize with a cooldown before first movement
        movementCooldown = random.nextInt(100) + 100; // 5-10 seconds before first movement
    }

    @Override
    public void tick() {
        final Mob mob = petInstance.getMob();
        final Player owner = petInstance.getPlayer().getOnlinePlayer();
        if (owner == null) return;

        if (isMoving) {
            // Handle ongoing movement
            movementDuration--;
            if (movementDuration <= 0) {
                // Stop movement
                mob.getPathfinder().stopPathfinding();
                animationHandler.stopAnimation("walking");
                animationHandler.playAnimation("idle", 0.5, 0.5, 1, false);
                isMoving = false;
                movementCooldown = random.nextInt(200) + 100; // 5-15 seconds until next movement
            }
        } else {
            // Check if we should start moving
            movementCooldown--;
            if (movementCooldown <= 0) {
                // Don't move if too far from owner
                final double distanceToOwner = mob.getLocation().distance(owner.getLocation());
                if (distanceToOwner < 10.0) {
                    // Find a random position to move to
                    final Location targetLocation = findRandomMovePosition(owner, mob);
                    if (targetLocation != null) {
                        // Start moving
                        animationHandler.stopAnimation("idle");
                        animationHandler.playAnimation("walking", 0.5, 0.5, 1, false);
                        mob.getPathfinder().moveTo(targetLocation, MOVEMENT_SPEED);
                        isMoving = true;
                        movementDuration = random.nextInt(60) + 40; // Move for 2-5 seconds
                    } else {
                        // Couldn't find valid position, try again soon
                        movementCooldown = 40;
                    }
                } else {
                    // Too far from owner, try again soon
                    movementCooldown = 60;
                }
            }
        }
    }

    private Location findRandomMovePosition(Player owner, Mob mob) {
        // Get base location (near owner)
        final Location ownerLoc = owner.getLocation();

        // Try to find valid position (up to 5 attempts)
        for (int i = 0; i < 5; i++) {
            // Random angle and distance
            final double angle = random.nextDouble() * 2 * Math.PI;
            final double distance = random.nextDouble() * MAX_WANDER_DISTANCE;

            // Calculate target position
            final double x = ownerLoc.getX() + Math.cos(angle) * distance;
            final double z = ownerLoc.getZ() + Math.sin(angle) * distance;

            // Use the same Y level as the owner to avoid height issues
            final Location targetLoc = new Location(ownerLoc.getWorld(), x, ownerLoc.getY(), z);

            // Check if position is not too far from current position
            if (targetLoc.distance(mob.getLocation()) < 7.0)
                return targetLoc;
        }

        return null; // No valid position found
    }

    @Override
    public void stop() {
        final Mob mob = petInstance.getMob();
        animationHandler.stopAnimation("idle");
        animationHandler.stopAnimation("walking");

        // Ensure we stop pathfinding when this goal ends
        if (isMoving)
            mob.getPathfinder().stopPathfinding();

        isMoving = false;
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
        // We only claim MOVE when actively moving to not interfere with other goals
        return isMoving ? EnumSet.of(GoalType.MOVE, GoalType.LOOK) : EnumSet.of(GoalType.LOOK);
    }
}