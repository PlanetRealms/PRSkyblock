package gg.mylittleplanet.skyblock.player.pet.entity.goal.impl;

import com.destroystokyo.paper.entity.ai.Goal;
import com.destroystokyo.paper.entity.ai.GoalKey;
import com.destroystokyo.paper.entity.ai.GoalType;
import com.ticxo.modelengine.api.animation.handler.AnimationHandler;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;
import java.util.Random;

public class PetLookAroundGoal implements Goal<@NotNull Mob> {
    private final @NotNull PlayerPetInstance petInstance;
    private final @NotNull AnimationHandler animationHandler;
    private final Random random = new Random();
    
    private int lookTimer = 0;
    private int nextLookTime;
    private Location lookTarget;

    public PetLookAroundGoal(@NotNull PlayerPetInstance petInstance) {
        this.petInstance = petInstance;
        this.animationHandler = petInstance.getActiveModel().getAnimationHandler();
        this.nextLookTime = random.nextInt(1200) + 1200; // 60-120 seconds in ticks
    }

    @Override
    public boolean shouldActivate() {
        final Player owner = petInstance.getPlayer().getOnlinePlayer();
        // Only look around if owner is online and pet is idle (not moving, not sleeping, not waving)
        if (owner == null) return false;

        nextLookTime--;
        if (nextLookTime <= 0) {
            final Mob mob = petInstance.getMob();

            // Generate random look target around pet
            final Location petLoc = mob.getLocation();
            final double x = petLoc.getX() + (random.nextDouble() - 0.5) * 10;
            final double z = petLoc.getZ() + (random.nextDouble() - 0.5) * 10;
            final double y = petLoc.getY() + random.nextDouble() * 3 - 1;

            lookTarget = new Location(petLoc.getWorld(), x, y, z);
            return true;
        }

        return false;
    }

    @Override
    public void start() {
        animationHandler.playAnimation("looking_around", 0, 0, 1, false);
        lookTimer = 60; // Look for 3 seconds (60 ticks)
    }

    @Override
    public void tick() {
        lookTimer--;

        // Look at the target location
        if (lookTarget != null) {
            final Mob mob = petInstance.getMob();
            mob.lookAt(lookTarget);
        }
    }

    @Override
    public void stop() {
        animationHandler.stopAnimation("looking_around");
        // Reset timer for next look around
        nextLookTime = random.nextInt(1200) + 1200; // 60-120 seconds
    }

    @Override
    public boolean shouldStayActive() {
        return lookTimer > 0;
    }

    @Override
    public @NotNull GoalKey<@NotNull Mob> getKey() {
        return GoalKey.of(Mob.class, new NamespacedKey(MLPSkyblock.INSTANCE, "pet_look_around_goal"));
    }

    @Override
    public @NotNull EnumSet<GoalType> getTypes() {
        return EnumSet.of(GoalType.LOOK);
    }
}