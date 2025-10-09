package gg.mylittleplanet.skyblock.player.pet.entity.goal.impl;

import com.destroystokyo.paper.entity.ai.Goal;
import com.destroystokyo.paper.entity.ai.GoalKey;
import com.destroystokyo.paper.entity.ai.GoalType;
import com.ticxo.modelengine.api.animation.handler.AnimationHandler;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.entity.goal.PetGoals;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PetFollowPlayerGoal implements Goal<@NotNull Mob> {
    private final @NotNull PlayerPetInstance petInstance;
    private static final double MIN_DISTANCE = 3.2; // Minimum distance to keep from player
    private static final double MAX_DISTANCE = 4.3; // Distance at which to start following
    private static final double SPRINT_THRESHOLD = 8.0; // Distance at which to start sprinting
    private static final double MAX_SPRINT_DISTANCE = 16.0; // Distance at which sprint reaches max speed
    private static final double MAX_SPEED_MULTIPLIER = 1.5;
    private static final double NORMAL_SPEED = 0.5;
    private static final double SPRINT_SPEED = 1.0;
    private static final float TELEPORT_DISTANCE = 25.0f;
    private static final double VERTICAL_FOLLOW_THRESHOLD = 0.9; // Vertical distance to start swimming up
    private static final int PATH_UPDATE_FREQUENCY = 5; // in ticks
    private static final double TELEPORT_OFFSET = 0.5; // Distance offset when teleporting near player
    private static final double ANIMATION_TRANSITION_TIME = 0.5; // Animation transition time
    private static final double ANIMATION_LOOKING_AROUND_SPEED = 1.3; // Speed multiplier for looking_around animation
    private static final double ANIMATION_SPEED_THRESHOLD = 0.1; // Threshold for animation speed change
    private static final double SWIM_SPEED_MULTIPLIER = 1.7; // Speed multiplier when swimming
    private static final double WATER_BLOCK_CHECK_INTERVAL = 0.5; // Interval for checking blocks when in water
    private static final double WATER_BLOCK_CHECK_DISTANCE = 0.8; // Distance to check for blocks when in water
    private static final double WATER_EXIT_HORIZONTAL_BOOST = 0.15; // Horizontal boost when exiting water
    private static final double WATER_SWIM_HORIZONTAL_BOOST = 0.08; // Horizontal boost when swimming
    private static final double WATER_EXIT_VERTICAL_BOOST = 0.15; // Vertical boost when exiting water
    private static final double WATER_SWIM_VERTICAL_BOOST = 0.06; // Vertical boost when swimming up
    private static final double WATER_EXIT_DISTANCE_THRESHOLD = 2.0; // Distance threshold for extra boost when exiting
    private static final double WATER_EXIT_EXTRA_BOOST = 0.3; // Extra vertical boost when very close to exit
    private static final double WATER_FLOAT_THRESHOLD = 0.01; // Threshold for applying float force
    private static final double WATER_FLOAT_FORCE = 0.02; // Force to keep pet afloat
    private static final double VERTICAL_MAX_OFFSET = 1.5; // Maximum vertical offset from player
    private static final double VERTICAL_DESCENT_FORCE = -0.07; // Force to bring pet down when too high

    // Animation state tracking
    private boolean wasMoving = false;
    private double lastSpeed = 0.0;
    private boolean isMoving = false;
    private int pathUpdateCounter = 0;

    // Water state tracking
    private boolean isInWater = false;
    private boolean wasInWater = false;

    public PetFollowPlayerGoal(@NotNull PlayerPetInstance petInstance) {
        this.petInstance = petInstance;
    }

    @Override
    public boolean shouldActivate() {
        final Player owner = petInstance.getPlayer().getOnlinePlayer();
        // Only activate if owner is online and pet is not close enough
        if (owner == null) return false;

        final Mob mob = petInstance.getMob();
        if (!mob.getWorld().equals(owner.getWorld())) return true; // Different worlds, need to follow

        final double distance = mob.getLocation().distance(owner.getLocation());
        return distance > MAX_DISTANCE; // Start following if more than maxDistance blocks away
    }

    @Override
    public void start() {
        final AnimationHandler animationHandler = petInstance.getActiveModel().getAnimationHandler();
        final Mob mob = petInstance.getMob();

        if (!mob.getWorld().equals(petInstance.getPlayer().getOnlinePlayer().getWorld())) {
            // Teleport pet to player if in different worlds
            mob.teleportAsync(petInstance.getPlayer().getOnlinePlayer().getLocation());
        }

        // Check water state
        isInWater = PetGoals.isEntityInWater(mob);
        wasInWater = isInWater;

        // Stop any current animations when starting to move
        if (isInWater) {
            animationHandler.stopAnimation("swim_idle");
            animationHandler.playAnimation("swim", 0, 0, 1, false);
        } else {
            animationHandler.stopAnimation("idle");
            animationHandler.playAnimation("looking_around", 0, 0, ANIMATION_LOOKING_AROUND_SPEED, false);
        }

        wasMoving = true;
        isMoving = true;
    }

    @Override
    public void tick() {
        final Player owner = petInstance.getPlayer().getOnlinePlayer();
        if (owner == null) return;

        final Mob mob = petInstance.getMob();
        if (!mob.getWorld().equals(owner.getWorld())) {
            // Teleport pet to player if in different worlds
            mob.teleportAsync(owner.getLocation());
            this.updateAnimationState(false, petInstance.getActiveModel().getAnimationHandler());
            return;
        }

        final double distance = mob.getLocation().distance(owner.getLocation());
        final AnimationHandler animationHandler = petInstance.getActiveModel().getAnimationHandler();

        // Check water state
        this.checkWaterState(mob, animationHandler);

        // Teleport if too far away
        if (distance > TELEPORT_DISTANCE && owner.isOnGround()) {
            // Teleport to a position near the player, not directly on them
            mob.teleportAsync(this.calculatePositionNearPlayer(owner, MIN_DISTANCE + TELEPORT_OFFSET));
            this.updateAnimationState(false, animationHandler);
            return;
        }

        // Update path more frequently to follow player's movement
        pathUpdateCounter++;
        if (pathUpdateCounter >= PATH_UPDATE_FREQUENCY) {
            pathUpdateCounter = 0;

            // Recalculate whether we should be moving
            final boolean shouldMove = distance > MIN_DISTANCE;

            // If we need to switch movement state
            if (shouldMove != isMoving) {
                isMoving = shouldMove;
                this.updateAnimationState(shouldMove, animationHandler);
            }

            // Inside the tick() method, replace the existing swimming section with:
            if (shouldMove) {
                // Calculate dynamic speed based on distance
                final double speed = this.calculateDynamicSpeed(distance);

                // Update movement animations
                this.updateMovementAnimation(animationHandler, speed);

                // Handle movement differently in water vs land
                if (isInWater) {
                    this.handleWaterMovement(mob, owner, speed);
                } else {
                    // Update pathfinding on land
                    mob.getPathfinder().moveTo(owner, speed);
                }
            } else {
                mob.getPathfinder().stopPathfinding();
            }
        }
    }

    /**
     * Check if the pet is in water and update animation state if needed
     */
    private void checkWaterState(Mob mob, AnimationHandler animationHandler) {
        final boolean currentlyInWater = PetGoals.isEntityInWater(mob);

        // If water state changed
        if (currentlyInWater != isInWater) {
            isInWater = currentlyInWater;

            // If we just entered water
            if (isInWater && !wasInWater) {
                wasInWater = true;
                // Stop land animations
                animationHandler.stopAnimation("idle");
                animationHandler.stopAnimation("walking");
                animationHandler.stopAnimation("walking_sprint");

                // Start appropriate water animation based on movement state
                if (isMoving)
                    animationHandler.playAnimation("swim", ANIMATION_TRANSITION_TIME, ANIMATION_TRANSITION_TIME, 1, false);
                else
                    animationHandler.playAnimation("swim_idle", ANIMATION_TRANSITION_TIME, ANIMATION_TRANSITION_TIME, 1, false);
            }
            // If we just exited water
            else if (!isInWater && wasInWater) {
                wasInWater = false;
                // Stop water animations
                animationHandler.stopAnimation("swim");
                animationHandler.stopAnimation("swim_idle");

                // Start appropriate land animation based on movement state
                if (isMoving) {
                    if (lastSpeed > NORMAL_SPEED)
                        animationHandler.playAnimation("walking_sprint", ANIMATION_TRANSITION_TIME, ANIMATION_TRANSITION_TIME, 1, false);
                    else {
                        System.out.println("START WALKING ANIMATION AFTER EXITING WATER");
                        animationHandler.playAnimation("walking", ANIMATION_TRANSITION_TIME, ANIMATION_TRANSITION_TIME, 1, false);
                    }
                } else {
                    animationHandler.playAnimation("idle", ANIMATION_TRANSITION_TIME, ANIMATION_TRANSITION_TIME, 1, false);
                }
            }
        }
    }

    /**
     * Updates movement animation based on speed and water state
     */
    private void updateMovementAnimation(AnimationHandler animationHandler, double speed) {
        // If in water, use swim animations
        if (isInWater) {
            if (isMoving) {
                if (!animationHandler.isPlayingAnimation("swim")) {
                    animationHandler.stopAnimation("swim_idle");
                    animationHandler.playAnimation("swim", ANIMATION_TRANSITION_TIME, ANIMATION_TRANSITION_TIME, 1, false);
                }
            } else {
                if (!animationHandler.isPlayingAnimation("swim_idle")) {
                    animationHandler.stopAnimation("swim");
                    animationHandler.playAnimation("swim_idle", ANIMATION_TRANSITION_TIME, ANIMATION_TRANSITION_TIME, 1, false);
                }
            }
            lastSpeed = speed;
            return;
        }

        // If on land, use normal animations
        final boolean correctAnimationPlaying = (speed > NORMAL_SPEED)
                ? animationHandler.isPlayingAnimation("walking_sprint")
                : animationHandler.isPlayingAnimation("walking");

        if (!correctAnimationPlaying || Math.abs(speed - lastSpeed) > ANIMATION_SPEED_THRESHOLD) {
            animationHandler.stopAnimation("walking");
            animationHandler.stopAnimation("walking_sprint");
            if (speed > NORMAL_SPEED)
                animationHandler.playAnimation("walking_sprint", ANIMATION_TRANSITION_TIME, ANIMATION_TRANSITION_TIME, 1, false);
            else {
                System.out.println("UPDATE WALKING ANIMATION SPEED");
                animationHandler.playAnimation("walking", ANIMATION_TRANSITION_TIME, ANIMATION_TRANSITION_TIME, 1, false);
            }
            lastSpeed = speed;
        }
    }

    /**
     * Handles pet movement in water, including vertical movement
     */
    private void handleWaterMovement(Mob mob, Player owner, double speed) {
        final Location petLoc = mob.getLocation();
        final Location ownerLoc = owner.getLocation();

        // Calculate horizontal distance
        final Location petLocFlat = petLoc.clone();
        final Location ownerLocFlat = ownerLoc.clone();
        petLocFlat.setY(0);
        ownerLocFlat.setY(0);
        final double horizontalDistance = petLocFlat.distance(ownerLocFlat);

        // Check if pet needs to swim up
        final boolean needsToSwimUp = ownerLoc.getY() > petLoc.getY() + VERTICAL_FOLLOW_THRESHOLD;

        // Calculate direction vector from pet to owner (horizontal only)
        final Vector direction = ownerLocFlat.toVector().subtract(petLocFlat.toVector()).normalize();

        // Update rotation - IMPORTANT: This needs to happen regardless of movement state
        // This fixes the rotation issue when transitioning from idle swimming
        final Location lookTarget = owner.getLocation();
        final float yaw = this.calculateYawToTarget(petLoc, lookTarget);
        mob.setRotation(yaw, mob.getPitch());

        // Force the rotation even when not moving
        mob.lookAt(lookTarget);

        // Check for solid blocks ahead that the pet could climb onto
        boolean needsToExitWater = false;
        for (double yOffset = 0; yOffset <= 1.0; yOffset += WATER_BLOCK_CHECK_INTERVAL) {
            Location checkLoc = petLoc.clone().add(direction.clone().multiply(WATER_BLOCK_CHECK_DISTANCE)).add(0, yOffset, 0);
            if (checkLoc.getBlock().getType().isSolid()) {
                needsToExitWater = true;
                break;
            }
        }

        // Always try to stay afloat even when idle
        mob.setJumping(needsToSwimUp || isInWater);

        // Apply movement when needed
        if (horizontalDistance > MIN_DISTANCE) {
            // Force update the navigation path to ensure proper rotation
            mob.getPathfinder().stopPathfinding();

            // Set a goal position that maintains the correct orientation
            final Location targetLoc = owner.getLocation().clone();
            mob.getPathfinder().moveTo(targetLoc, speed * SWIM_SPEED_MULTIPLIER);

            // Add boost when swimming up or trying to exit water
            if (needsToSwimUp || needsToExitWater) {
                final Vector moveDirection = ownerLoc.toVector().subtract(petLoc.toVector()).normalize();

                // Horizontal boost - stronger when trying to exit water
                final double horizontalBoost = needsToExitWater ? WATER_EXIT_HORIZONTAL_BOOST : WATER_SWIM_HORIZONTAL_BOOST;
                moveDirection.setX(moveDirection.getX() * horizontalBoost);
                moveDirection.setZ(moveDirection.getZ() * horizontalBoost);

                // Vertical boost - stronger when trying to exit water
                final double verticalBoost = needsToExitWater ? WATER_EXIT_VERTICAL_BOOST : WATER_SWIM_VERTICAL_BOOST;
                moveDirection.setY(verticalBoost);

                // Apply the boost
                mob.setVelocity(mob.getVelocity().add(moveDirection));

                // Extra jump boost when very close to the edge to help climb out
                if (needsToExitWater && horizontalDistance < WATER_EXIT_DISTANCE_THRESHOLD) {
                    // Apply stronger upward impulse when very close to exit point
                    mob.setVelocity(mob.getVelocity().add(new Vector(0, WATER_EXIT_EXTRA_BOOST, 0)));
                    // Enforce jumping to help with the climb
                    mob.setJumping(true);
                }
            }
        } else {
            // Even when we stop pathfinding, apply a small upward force to stay afloat
            mob.getPathfinder().stopPathfinding();

            if (isInWater) {
                // Apply a gentle upward force to keep the pet from sinking
                final Vector currentVelocity = mob.getVelocity();
                if (currentVelocity.getY() < WATER_FLOAT_THRESHOLD) {
                    // Only add upward force if not already moving upward
                    currentVelocity.setY(WATER_FLOAT_FORCE);
                    mob.setVelocity(currentVelocity);
                }
            }
        }

        // If the pet is too high above the player, apply a downward force
        // But don't do this if the pet is trying to exit water onto a solid block
        if (petLoc.getY() > ownerLoc.getY() + VERTICAL_MAX_OFFSET && !needsToExitWater) {
            final Vector currentVelocity = mob.getVelocity();
            currentVelocity.setY(VERTICAL_DESCENT_FORCE);
            mob.setVelocity(currentVelocity);
        }
    }

    // Add this helper method to calculate the correct yaw angle
    private float calculateYawToTarget(Location source, Location target) {
        final double dx = target.getX() - source.getX();
        final double dz = target.getZ() - source.getZ();
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        while (yaw < 0)
            yaw += 360;
        return yaw;
    }

    /**
     * Calculates a dynamic speed based on distance from the player
     */
    private double calculateDynamicSpeed(double distance) {
        if (distance <= SPRINT_THRESHOLD) {
            return NORMAL_SPEED;
        } else {
            // Calculate a multiplier between 1.0 and MAX_SPEED_MULTIPLIER based on distance
            final double distanceFactor = Math.min(1.0, (distance - SPRINT_THRESHOLD) / (MAX_SPRINT_DISTANCE - SPRINT_THRESHOLD));
            final double multiplier = 1.0 + distanceFactor * (MAX_SPEED_MULTIPLIER - 1.0);
            return SPRINT_SPEED * multiplier;
        }
    }

    private void updateAnimationState(boolean moving, AnimationHandler animationHandler) {
        // Update movement state
        isMoving = moving;

        // If in water, update water animations
        if (isInWater) {
            if (moving && !animationHandler.isPlayingAnimation("swim")) {
                animationHandler.stopAnimation("swim_idle");
                animationHandler.playAnimation("swim", ANIMATION_TRANSITION_TIME, ANIMATION_TRANSITION_TIME, 1, false);
            } else if (!moving && !animationHandler.isPlayingAnimation("swim_idle")) {
                animationHandler.stopAnimation("swim");
                animationHandler.playAnimation("swim_idle", ANIMATION_TRANSITION_TIME, ANIMATION_TRANSITION_TIME, 1, false);
            }
            wasMoving = moving;
            return;
        }

        // If on land, update land animations
        if (moving && !wasMoving) {
            // Start moving
            animationHandler.stopAnimation("idle");
            final double speed = lastSpeed > NORMAL_SPEED ? SPRINT_SPEED : NORMAL_SPEED;
            if (speed > NORMAL_SPEED)
                animationHandler.playAnimation("walking_sprint", ANIMATION_TRANSITION_TIME, ANIMATION_TRANSITION_TIME, 1, false);
            else {
                System.out.println("START WALKING ANIMATION");
                animationHandler.playAnimation("walking", ANIMATION_TRANSITION_TIME, ANIMATION_TRANSITION_TIME, 1, false);
            }
            wasMoving = true;
        } else if (!moving && wasMoving) {
            // Stop moving
            animationHandler.stopAnimation("walking");
            animationHandler.stopAnimation("walking_sprint");
            animationHandler.playAnimation("idle", ANIMATION_TRANSITION_TIME, ANIMATION_TRANSITION_TIME, 1, false);
            wasMoving = false;
        }
    }

    /**
     * Calculates a position near the player at the specified distance
     */
    private Location calculatePositionNearPlayer(Player player, double targetDistance) {
        final Location playerLoc = player.getLocation();
        final Location petLoc = petInstance.getMob().getLocation();

        // Calculate direction vector from player to pet
        double dirX = petLoc.getX() - playerLoc.getX();
        double dirZ = petLoc.getZ() - playerLoc.getZ();

        // Normalize the direction vector
        final double length = Math.sqrt(dirX * dirX + dirZ * dirZ);
        if (length < 0.1) {
            // If too close or same position, pick a random direction
            final double angle = Math.random() * 2 * Math.PI;
            dirX = Math.cos(angle);
            dirZ = Math.sin(angle);
        } else {
            dirX /= length;
            dirZ /= length;
        }

        // Calculate new position at the target distance
        final double newX = playerLoc.getX() + dirX * targetDistance;
        final double newZ = playerLoc.getZ() + dirZ * targetDistance;

        return new Location(playerLoc.getWorld(), newX, playerLoc.getY(), newZ);
    }

    @Override
    public void stop() {
        final AnimationHandler animationHandler = petInstance.getActiveModel().getAnimationHandler();

        // Stop all movement animations when goal ends
        animationHandler.stopAnimation("walking");
        animationHandler.stopAnimation("walking_sprint");
        animationHandler.stopAnimation("swim");
        animationHandler.stopAnimation("swim_idle");

        // Start idle animation based on water state
        if (isInWater)
            animationHandler.playAnimation("swim_idle", ANIMATION_TRANSITION_TIME, ANIMATION_TRANSITION_TIME, 1, false);
        else
            animationHandler.playAnimation("idle", ANIMATION_TRANSITION_TIME, ANIMATION_TRANSITION_TIME, 1, false);

        wasMoving = false;
        isMoving = false;
    }

    @Override
    public boolean shouldStayActive() {
        final Player owner = petInstance.getPlayer().getOnlinePlayer();
        if (owner == null) return false;

        final Mob mob = petInstance.getMob();

        if (!mob.getWorld().equals(owner.getWorld())) return true; // Different worlds, need to follow

        final double distance = mob.getLocation().distance(owner.getLocation());
        return distance > MIN_DISTANCE || isMoving; // Continue until reaching minimum distance
    }

    @Override
    public @NotNull GoalKey<@NotNull Mob> getKey() {
        return GoalKey.of(Mob.class, new NamespacedKey(INSTANCE, "pet_follow_player"));
    }

    @Override
    public @NotNull EnumSet<GoalType> getTypes() {
        return EnumSet.of(GoalType.MOVE, GoalType.LOOK);
    }
}