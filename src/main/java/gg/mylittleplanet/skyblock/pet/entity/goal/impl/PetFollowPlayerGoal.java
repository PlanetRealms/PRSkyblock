package gg.mylittleplanet.skyblock.pet.entity.goal.impl;

import com.destroystokyo.paper.entity.ai.Goal;
import com.destroystokyo.paper.entity.ai.GoalKey;
import com.destroystokyo.paper.entity.ai.GoalType;
import com.ticxo.modelengine.api.animation.AnimationPropertyRegistry;
import com.ticxo.modelengine.api.animation.BlueprintAnimation;
import com.ticxo.modelengine.api.animation.handler.AnimationHandler;
import com.ticxo.modelengine.api.animation.property.IAnimationProperty;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.pet.PlayerPetInstance;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;

public class PetFollowPlayerGoal implements Goal<@NotNull Mob> {
    private final @NotNull PlayerPetInstance petInstance;
    private final @NotNull AnimationHandler animationHandler;
    private final double normalSpeed;
    private final double sprintSpeed;
    private final float teleportDistance;

    // Animation state tracking
    private boolean wasMoving = false;
    private double lastSpeed = 0.0;

    public PetFollowPlayerGoal(@NotNull PlayerPetInstance petInstance, double normalSpeed, double sprintSpeed, float teleportDistance) {
        this.petInstance = petInstance;
        this.animationHandler = petInstance.getActiveModel().getAnimationHandler();
        this.normalSpeed = normalSpeed;
        this.sprintSpeed = sprintSpeed;
        this.teleportDistance = teleportDistance;
    }

    @Override
    public boolean shouldActivate() {
        final Player owner = petInstance.getPlayer().getOnlinePlayer();
        // Only activate if owner is online and pet is not close enough
        if (owner == null) return false;

        final Mob mob = petInstance.getMob();
        final double distance = mob.getLocation().distance(owner.getLocation());
        return distance > 2.5; // Start following if more than 2.5 blocks away
    }

    @Override
    public void start() {
        // Stop any current animations when starting to move
        animationHandler.stopAnimation("idle");
        animationHandler.playAnimation("looking_around", 0, 0, 1, false);
        wasMoving = true;
    }

    @Override
    public void tick() {
        final Player owner = petInstance.getPlayer().getOnlinePlayer();
        if (owner == null) return;

        final Mob mob = petInstance.getMob();
        final double distance = mob.getLocation().distance(owner.getLocation());

        // Teleport if too far away
        if (distance > teleportDistance) {
            mob.teleport(owner.getLocation());
            animationHandler.stopAnimation("walking");
            animationHandler.stopAnimation("walking_sprint");
            return;
        }

        // Determine movement speed based on distance
        final double speed = distance > 8.0 ? sprintSpeed : normalSpeed;

        // Handle walking vs sprinting animations
        if (speed != lastSpeed) {
            if (speed >= 0.3) {
                animationHandler.stopAnimation("walking");
                System.out.println("PLAY ANIMATION");
                animationHandler.playAnimation("walking_sprint", 0, 0, 1, false);
                     //   .setForceLoopMode(BlueprintAnimation.LoopMode.LOOP);
            } else {
                animationHandler.stopAnimation("walking_sprint");
                animationHandler.playAnimation("walking", 0, 0, 1, false);
                      //  .setForceLoopMode(BlueprintAnimation.LoopMode.LOOP);
            }
            lastSpeed = speed;
        }

        // Move towards owner
        mob.getPathfinder().moveTo(owner, speed);
    }

    @Override
    public void stop() {
        // Stop movement animations when goal ends
        animationHandler.stopAnimation("walking");
        animationHandler.stopAnimation("walking_sprint");

        wasMoving = false;
    }

    @Override
    public boolean shouldStayActive() {
        final Player owner = petInstance.getPlayer().getOnlinePlayer();
        if (owner == null) return false;

        final Mob mob = petInstance.getMob();
        final double distance = mob.getLocation().distance(owner.getLocation());
        return distance > 1.5; // Continue until very close
    }

    @Override
    public @NotNull GoalKey<@NotNull Mob> getKey() {
        return GoalKey.of(Mob.class, new NamespacedKey(MLPSkyblock.INSTANCE, "pet_follow_player"));
    }

    @Override
    public @NotNull EnumSet<GoalType> getTypes() {
        return EnumSet.of(GoalType.MOVE, GoalType.LOOK);
    }
}