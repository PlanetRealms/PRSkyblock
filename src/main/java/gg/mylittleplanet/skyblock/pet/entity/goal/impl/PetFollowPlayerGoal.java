package gg.mylittleplanet.skyblock.pet.entity.goal.impl;

import com.destroystokyo.paper.entity.ai.Goal;
import com.destroystokyo.paper.entity.ai.GoalKey;
import com.destroystokyo.paper.entity.ai.GoalType;
import com.ticxo.modelengine.api.animation.handler.AnimationHandler;
import gg.mylittleplanet.skyblock.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.pet.entity.goal.PetGoals;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PetFollowPlayerGoal implements Goal<@NotNull Mob> {
    private final @NotNull PlayerPetInstance petInstance;
    private final double normalSpeed;
    private final double baseSprintSpeed;
    private final float teleportDistance;
    private static final double MIN_DISTANCE = 3.2; // Minimum distance to keep from player
    private static final double MAX_DISTANCE = 4.3; // Distance at which to start following
    private static final double SPRINT_THRESHOLD = 8.0; // Distance at which to start sprinting
    private static final double MAX_SPRINT_DISTANCE = 16.0; // Distance at which sprint reaches max speed
    private static final double MAX_SPEED_MULTIPLIER = 1.5; // Maximum multiplier for sprint speed
    private static final double SWIM_SPEED = 0.4; // Slightly slower in water

    // Animation state tracking
    private boolean wasMoving = false;
    private double lastSpeed = 0.0;
    private boolean isMoving = false;
    private int pathUpdateCounter = 0;

    // Water state tracking
    private boolean isInWater = false;
    private boolean wasInWater = false;

    public PetFollowPlayerGoal(@NotNull PlayerPetInstance petInstance, double normalSpeed, double sprintSpeed, float teleportDistance) {
        this.petInstance = petInstance;
        this.normalSpeed = normalSpeed;
        this.baseSprintSpeed = sprintSpeed;
        this.teleportDistance = teleportDistance;
    }

    @Override
    public boolean shouldActivate() {
        final Player owner = petInstance.getPlayer().getOnlinePlayer();
        // Only activate if owner is online and pet is not close enough
        if (owner == null) return false;

        final Mob mob = petInstance.getMob();
        final double distance = mob.getLocation().distance(owner.getLocation());
        return distance > MAX_DISTANCE; // Start following if more than maxDistance blocks away
    }

    @Override
    public void start() {
        final AnimationHandler animationHandler = petInstance.getActiveModel().getAnimationHandler();
        final Mob mob = petInstance.getMob();

        // Check water state
        isInWater = PetGoals.isEntityInWater(mob);
        wasInWater = isInWater;

        // Stop any current animations when starting to move
        if (isInWater) {
            animationHandler.stopAnimation("swim_idle");
            animationHandler.playAnimation("swim", 0, 0, 1, false);
        } else {
            animationHandler.stopAnimation("idle");
            animationHandler.playAnimation("looking_around", 0, 0, 1.3, false);
        }

        wasMoving = true;
        isMoving = true;
    }

    @Override
    public void tick() {
        final Player owner = petInstance.getPlayer().getOnlinePlayer();
        if (owner == null) return;

        final Mob mob = petInstance.getMob();
        final double distance = mob.getLocation().distance(owner.getLocation());
        final AnimationHandler animationHandler = petInstance.getActiveModel().getAnimationHandler();

        // Check water state
        checkWaterState(mob, animationHandler);

        // Teleport if too far away
        if (distance > teleportDistance) {
            // Teleport to a position near the player, not directly on them
            mob.teleportAsync(this.calculatePositionNearPlayer(owner, MIN_DISTANCE + 0.5));
            this.updateAnimationState(false, animationHandler);
            return;
        }

        // Update path more frequently to follow player's movement
        pathUpdateCounter++;
        if (pathUpdateCounter >= 5) { // Update path every 5 ticks (0.25 seconds)
            pathUpdateCounter = 0;

            // Recalculate whether we should be moving
            final boolean shouldMove = distance > MIN_DISTANCE;

            // If we need to switch movement state
            if (shouldMove != isMoving) {
                isMoving = shouldMove;
                this.updateAnimationState(shouldMove, animationHandler);
            }

            if (shouldMove) {
                // Calculate dynamic speed based on distance
                double speed = calculateDynamicSpeed(distance);

                // Reduce speed in water
                if (isInWater) {
                    speed = Math.min(speed, SWIM_SPEED);
                }

                // Update movement animations
                updateMovementAnimation(animationHandler, speed);

                // Update pathfinding
                mob.getPathfinder().moveTo(owner, speed);
            } else {
                mob.getPathfinder().stopPathfinding();
            }
        }
    }

    /**
     * Check if the pet is in water and update animation state if needed
     */
    private void checkWaterState(Mob mob, AnimationHandler animationHandler) {
        boolean currentlyInWater = PetGoals.isEntityInWater(mob);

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
                if (isMoving) {
                    animationHandler.playAnimation("swim", 0.5, 0.5, 1, false);
                } else {
                    animationHandler.playAnimation("swim_idle", 0.5, 0.5, 1, false);
                }
            }
            // If we just exited water
            else if (!isInWater && wasInWater) {
                wasInWater = false;
                // Stop water animations
                animationHandler.stopAnimation("swim");
                animationHandler.stopAnimation("swim_idle");

                // Start appropriate land animation based on movement state
                if (isMoving) {
                    if (lastSpeed > normalSpeed) {
                        animationHandler.playAnimation("walking_sprint", 0.5, 0.5, 1, false);
                    } else {
                        animationHandler.playAnimation("walking", 0.5, 0.5, 1, false);
                    }
                } else {
                    animationHandler.playAnimation("idle", 0.5, 0.5, 1, false);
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
                    animationHandler.playAnimation("swim", 0.5, 0.5, 1, false);
                }
            } else {
                if (!animationHandler.isPlayingAnimation("swim_idle")) {
                    animationHandler.stopAnimation("swim");
                    animationHandler.playAnimation("swim_idle", 0.5, 0.5, 1, false);
                }
            }
            lastSpeed = speed;
            return;
        }

        // If on land, use normal animations
        final boolean correctAnimationPlaying = (speed > normalSpeed)
                ? animationHandler.isPlayingAnimation("walking_sprint")
                : animationHandler.isPlayingAnimation("walking");

        if (!correctAnimationPlaying || Math.abs(speed - lastSpeed) > 0.1) {
            animationHandler.stopAnimation("walking");
            animationHandler.stopAnimation("walking_sprint");
            if (speed > normalSpeed)
                animationHandler.playAnimation("walking_sprint", 0.5, 0.5, 1, false);
            else
                animationHandler.playAnimation("walking", 0.5, 0.5, 1, false);
            lastSpeed = speed;
        }
    }

    /**
     * Calculates a dynamic speed based on distance from the player
     */
    private double calculateDynamicSpeed(double distance) {
        if (distance <= SPRINT_THRESHOLD) {
            return normalSpeed;
        } else {
            // Calculate a multiplier between 1.0 and MAX_SPEED_MULTIPLIER based on distance
            final double distanceFactor = Math.min(1.0, (distance - SPRINT_THRESHOLD) / (MAX_SPRINT_DISTANCE - SPRINT_THRESHOLD));
            final double multiplier = 1.0 + distanceFactor * (MAX_SPEED_MULTIPLIER - 1.0);
            return baseSprintSpeed * multiplier;
        }
    }

    private void updateAnimationState(boolean moving, AnimationHandler animationHandler) {
        // Update movement state
        isMoving = moving;

        // If in water, update water animations
        if (isInWater) {
            if (moving && !animationHandler.isPlayingAnimation("swim")) {
                animationHandler.stopAnimation("swim_idle");
                animationHandler.playAnimation("swim", 0.5, 0.5, 1, false);
            } else if (!moving && !animationHandler.isPlayingAnimation("swim_idle")) {
                animationHandler.stopAnimation("swim");
                animationHandler.playAnimation("swim_idle", 0.5, 0.5, 1, false);
            }
            wasMoving = moving;
            return;
        }

        // If on land, update land animations
        if (moving && !wasMoving) {
            // Start moving
            animationHandler.stopAnimation("idle");
            final double speed = lastSpeed > normalSpeed ? baseSprintSpeed : normalSpeed;
            if (speed > normalSpeed)
                animationHandler.playAnimation("walking_sprint", 0.5, 0.5, 1, false);
            else
                animationHandler.playAnimation("walking", 0.5, 0.5, 1, false);
            wasMoving = true;
        } else if (!moving && wasMoving) {
            // Stop moving
            animationHandler.stopAnimation("walking");
            animationHandler.stopAnimation("walking_sprint");
            animationHandler.playAnimation("idle", 0.5, 0.5, 1, false);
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
        if (isInWater) {
            animationHandler.playAnimation("swim_idle", 0.5, 0.5, 1, false);
        } else {
            animationHandler.playAnimation("idle", 0.5, 0.5, 1, false);
        }

        wasMoving = false;
        isMoving = false;
    }

    @Override
    public boolean shouldStayActive() {
        final Player owner = petInstance.getPlayer().getOnlinePlayer();
        if (owner == null) return false;

        final Mob mob = petInstance.getMob();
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