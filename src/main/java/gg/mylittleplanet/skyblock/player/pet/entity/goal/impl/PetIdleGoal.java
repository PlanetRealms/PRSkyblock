package gg.mylittleplanet.skyblock.player.pet.entity.goal.impl;

import com.destroystokyo.paper.entity.ai.Goal;
import com.destroystokyo.paper.entity.ai.GoalKey;
import com.destroystokyo.paper.entity.ai.GoalType;
import com.ticxo.modelengine.api.animation.handler.AnimationHandler;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.entity.goal.PetGoals;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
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
    private boolean animationStopped = false;
    private Location currentTarget = null;
    private static final double MAX_WANDER_DISTANCE = 5.0;
    private static final double MOVEMENT_SPEED = 0.5;
    private static final double WATER_MOVEMENT_SPEED = 0.4; // Slower in water
    private static final double PLAYER_AVOIDANCE_RADIUS = 2.5;
    private static final int PATH_CHECK_INTERVAL = 5; // Check path validity every 5 ticks
    private int pathCheckCounter = 0;

    // Water state tracking
    private boolean isInWater = false;
    private boolean wasInWater = false;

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
        // Check if in water when starting idle
        final Mob mob = petInstance.getMob();
        isInWater = PetGoals.isEntityInWater(mob);

        // Play appropriate idle animation based on water state
        if (isInWater) {
            animationHandler.playAnimation("swim_idle", 0, 0, 1, false);
        } else {
            animationHandler.playAnimation("idle", 0, 0, 1, false);
        }

        // Initialize with a cooldown before first movement
        movementCooldown = random.nextInt(100) + 100; // 5-10 seconds before first movement
        animationStopped = false;
        wasInWater = isInWater;
    }

    @Override
    public void tick() {
        final Mob mob = petInstance.getMob();
        final Player owner = petInstance.getPlayer().getOnlinePlayer();
        if (owner == null) return;

        // Check water state
        checkWaterState(mob);

        // Apply buoyancy when in water (add this)
        if (isInWater) {
            applyBuoyancy(mob, owner);
        }

        if (isMoving) {
            pathCheckCounter++;

            // Check if path is blocked or reached target
            if (pathCheckCounter >= PATH_CHECK_INTERVAL) {
                pathCheckCounter = 0;

                if (this.isPathBlockedByPlayer(mob, currentTarget, owner) ||
                        (currentTarget != null && mob.getLocation().distanceSquared(currentTarget) < 0.5)) {
                    this.stopMoving(mob);
                    return;
                }
            }

            // Handle ongoing movement
            movementDuration--;
            if (movementDuration <= 0) {
                stopMoving(mob);
            }
        } else {
            // Check if we should start moving
            movementCooldown--;
            if (movementCooldown <= 0 && !isInWater) { // Optional: Don't wander if in water
                // Don't move if too far from owner
                final double distanceToOwner = mob.getLocation().distance(owner.getLocation());
                if (distanceToOwner < 10.0) {
                    // Find a random position to move to
                    final Location targetLocation = this.findRandomMovePosition(owner, mob);
                    if (targetLocation != null && !this.isPathBlockedByPlayer(mob, targetLocation, owner)) {
                        // Start moving with appropriate animation based on water state
                        if (isInWater) {
                            animationHandler.stopAnimation("swim_idle");
                            animationHandler.playAnimation("swim", 0.5, 0.5, 1, false);
                        } else {
                            animationHandler.stopAnimation("idle");
                            animationHandler.playAnimation("walking", 0.5, 0.5, 1, false);
                        }

                        // Set movement parameters with speed based on water state
                        mob.getPathfinder().moveTo(targetLocation, isInWater ? WATER_MOVEMENT_SPEED : MOVEMENT_SPEED);
                        isMoving = true;
                        animationStopped = false;
                        currentTarget = targetLocation;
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

    /**
     * Applies buoyancy to keep the pet from sinking when in water
     */
    private void applyBuoyancy(Mob mob, Player owner) {
        Vector currentVelocity = mob.getVelocity();
        Location petLoc = mob.getLocation();

        // Target Y position - keep pet partially submerged
        // Use the water block's Y position (not the player's) as reference
        double waterBlockY = petLoc.getBlock().getY();
        double targetY = waterBlockY + 0.3; // Keep mostly submerged
        double yDifference = targetY - petLoc.getY();

        // Apply minimal vertical force based on position
        if (yDifference > 0.3) {
            // Need to rise but very gently
            currentVelocity.setY(Math.min(0.01, yDifference * 0.02));
        } else if (yDifference < -0.1) {
            // Need to sink - very gentle downward force
            currentVelocity.setY(Math.max(-0.01, yDifference * 0.02));
        } else {
            // Near ideal position - extremely subtle adjustment
            // Just enough to prevent sinking but not enough to rise
            currentVelocity.setY(0.002);
        }

        // If pet is above water surface, apply stronger downward force
        if (petLoc.getY() > waterBlockY + 0.5) {
            currentVelocity.setY(-0.02);
        }

        // Cancel horizontal movement when not actively moving
        if (!isMoving) {
            currentVelocity.setX(0);
            currentVelocity.setZ(0);
        }

        mob.setVelocity(currentVelocity);
    }

    /**
     * Check if the entity is in water and update animation state if needed
     */
    private void checkWaterState(Mob mob) {
        boolean currentlyInWater = PetGoals.isEntityInWater(mob);

        if (currentlyInWater != isInWater) {
            isInWater = currentlyInWater;

            // Update animations based on water state change
            if (isInWater && !wasInWater) {
                // Entered water
                wasInWater = true;
                if (isMoving) {
                    animationHandler.stopAnimation("walking");
                    animationHandler.playAnimation("swim", 0.5, 0.5, 1, false);
                } else {
                    animationHandler.stopAnimation("idle");
                    animationHandler.playAnimation("swim_idle", 0.5, 0.5, 1, false);
                }
            } else if (!isInWater && wasInWater) {
                // Exited water
                wasInWater = false;
                if (isMoving) {
                    animationHandler.stopAnimation("swim");
                    animationHandler.playAnimation("walking", 0.5, 0.5, 1, false);
                } else {
                    animationHandler.stopAnimation("swim_idle");
                    animationHandler.playAnimation("idle", 0.5, 0.5, 1, false);
                }
            }
        }
    }

    private void stopMoving(Mob mob) {
        // Stop movement
        mob.getPathfinder().stopPathfinding();

        // Ensure animation is stopped only once
        if (!animationStopped) {
            if (isInWater) {
                animationHandler.stopAnimation("swim");
                animationHandler.playAnimation("swim_idle", 0.5, 0.5, 1, false);
            } else {
                animationHandler.stopAnimation("walking");
                animationHandler.playAnimation("idle", 0.5, 0.5, 1, false);
            }
            animationStopped = true;
        }

        isMoving = false;
        currentTarget = null;
        movementCooldown = random.nextInt(200) + 100; // 5-15 seconds until next movement
    }

    private boolean isPathBlockedByPlayer(Mob mob, Location target, Player player) {
        if (target == null) return false;

        // Simple path intersection check with player position
        final Vector mobPos = mob.getLocation().toVector();
        final Vector targetPos = target.toVector();
        final Vector playerPos = player.getLocation().toVector();

        // Calculate direction vector
        final Vector direction = targetPos.clone().subtract(mobPos).normalize();

        // Distance from mob to target
        final double distanceToTarget = mob.getLocation().distance(target);

        // Check if player is within avoidance radius of the path
        for (double d = 0; d < distanceToTarget; d += 0.5) {
            final Vector pointOnPath = mobPos.clone().add(direction.clone().multiply(d));
            if (pointOnPath.distance(playerPos) < PLAYER_AVOIDANCE_RADIUS)
                return true;
        }

        return false;
    }

    private Location findRandomMovePosition(Player owner, Mob mob) {
        // Get base location (near owner)
        final Location ownerLoc = owner.getLocation();

        // Try to find valid position (up to 8 attempts)
        for (int i = 0; i < 8; i++) {
            // Random angle and distance
            final double angle = random.nextDouble() * 2 * Math.PI;
            final double distance = 1.0 + (random.nextDouble() * (MAX_WANDER_DISTANCE - 1.0));

            // Calculate target position
            final double x = ownerLoc.getX() + Math.cos(angle) * distance;
            final double z = ownerLoc.getZ() + Math.sin(angle) * distance;

            // Use the same Y level as the owner to avoid height issues
            final Location targetLoc = new Location(ownerLoc.getWorld(), x, ownerLoc.getY(), z);

            // Check if position is not too far from current position and not too close to player
            if (targetLoc.distance(mob.getLocation()) < 7.0 &&
                    targetLoc.distance(owner.getLocation()) > PLAYER_AVOIDANCE_RADIUS)
                return targetLoc;
        }

        return null; // No valid position found
    }

    @Override
    public void stop() {
        final Mob mob = petInstance.getMob();

        // Ensure animations are properly stopped based on water state
        if (isInWater) {
            animationHandler.stopAnimation("swim");
            animationHandler.stopAnimation("swim_idle");
        } else {
            animationHandler.stopAnimation("idle");
            animationHandler.stopAnimation("walking");
        }

        // Ensure we stop pathfinding when this goal ends
        if (isMoving)
            mob.getPathfinder().stopPathfinding();

        isMoving = false;
        animationStopped = true;
        currentTarget = null;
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