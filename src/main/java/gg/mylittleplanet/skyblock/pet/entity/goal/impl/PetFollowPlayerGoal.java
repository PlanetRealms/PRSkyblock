package gg.mylittleplanet.skyblock.pet.entity.goal.impl;

import com.destroystokyo.paper.entity.ai.Goal;
import com.destroystokyo.paper.entity.ai.GoalKey;
import com.destroystokyo.paper.entity.ai.GoalType;
import com.ticxo.modelengine.api.animation.handler.AnimationHandler;
import gg.mylittleplanet.skyblock.pet.PlayerPetInstance;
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

    // Animation state tracking
    private boolean wasMoving = false;
    private double lastSpeed = 0.0;
    private boolean isMoving = false;
    private int pathUpdateCounter = 0;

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
        // Stop any current animations when starting to move
        animationHandler.stopAnimation("idle");
        animationHandler.playAnimation("looking_around", 0, 0, 1.2, false);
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

        // Teleport if too far away
        if (distance > teleportDistance) {
            // Teleport to a position near the player, not directly on them
            mob.teleport(this.calculatePositionNearPlayer(owner, MIN_DISTANCE + 0.5));
            this.updateAnimationState(false, animationHandler);
            return;
        }

        // Update path more frequently to follow player's movement
        pathUpdateCounter++;
        if (pathUpdateCounter >= 5) { // Update path every 5 ticks (0.25 seconds)
            pathUpdateCounter = 0;

            // Recalculate whether we should be moving
            boolean shouldMove = distance > MIN_DISTANCE;

            // If we need to switch movement state
            if (shouldMove != isMoving) {
                isMoving = shouldMove;
                this.updateAnimationState(shouldMove, animationHandler);
            }

            if (shouldMove) {
                // Calculate dynamic speed based on distance
                final double speed = calculateDynamicSpeed(distance);
                boolean correctAnimationPlaying = (speed > normalSpeed)
                        ? animationHandler.isPlayingAnimation("walking_sprint")
                        : animationHandler.isPlayingAnimation("walking");

                if (!correctAnimationPlaying || Math.abs(speed - lastSpeed) > 0.1) {
                    animationHandler.stopAnimation("walking");
                    animationHandler.stopAnimation("walking_sprint");
                    if (speed > normalSpeed) {
                        animationHandler.playAnimation("walking_sprint", 0.5, 0.5, 1, false);
                    } else {
                        animationHandler.playAnimation("walking", 0.5, 0.5, 1, false);
                    }
                    lastSpeed = speed;
                }

                mob.getPathfinder().moveTo(owner, speed);
            } else {
                mob.getPathfinder().stopPathfinding();
                // Optionally, ensure idle animation also always plays when stopped
            }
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
            double distanceFactor = Math.min(1.0, (distance - SPRINT_THRESHOLD) / (MAX_SPRINT_DISTANCE - SPRINT_THRESHOLD));
            double multiplier = 1.0 + distanceFactor * (MAX_SPEED_MULTIPLIER - 1.0);
            return baseSprintSpeed * multiplier;
        }
    }

    private void updateAnimationState(boolean moving, AnimationHandler animationHandler) {
        if (moving && !wasMoving) {
            // Start moving
            animationHandler.stopAnimation("idle");
            double speed = lastSpeed > normalSpeed ? baseSprintSpeed : normalSpeed;
            if (speed > normalSpeed) {
                animationHandler.playAnimation("walking_sprint", 0.5, 0.5, 1, false);
            } else {
                animationHandler.playAnimation("walking", 0.5, 0.5, 1, false);
            }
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
            double angle = Math.random() * 2 * Math.PI;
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

        // Stop movement animations when goal ends
        animationHandler.stopAnimation("walking");
        animationHandler.stopAnimation("walking_sprint");
        animationHandler.playAnimation("idle", 0.5, 0.5, 1, false);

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