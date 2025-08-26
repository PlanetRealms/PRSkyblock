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

import java.util.*;

public class PetWaveGoal implements Goal<@NotNull Mob> {
    private final @NotNull PlayerPetInstance petInstance;
    private final @NotNull AnimationHandler animationHandler;
    private final double waveDistance;
    private final int waveDurationTicks;
    private boolean hasWavedOnSpawn = false;

    private int waveTimer = 0;
    // FIXME won't it keep waving at players??
    private Player waveTarget = null;

    public PetWaveGoal(@NotNull PlayerPetInstance petInstance, double waveDistance, int waveDurationTicks) {
        this.petInstance = petInstance;
        this.animationHandler = petInstance.getActiveModel().getAnimationHandler();
        this.waveDistance = waveDistance;
        this.waveDurationTicks = waveDurationTicks;
    }

    @Override
    public boolean shouldActivate() {
        final Player owner = petInstance.getPlayer().getOnlinePlayer();
        // Don't wave if owner is not online or if pet is sleeping/moving
        if (owner == null) return false;

        if (!hasWavedOnSpawn) {
            hasWavedOnSpawn = true;
            waveTarget = owner;
            return true;
        }

        final Mob mob = petInstance.getMob();
        // Find nearby players (excluding owner)
        waveTarget = mob.getWorld().getNearbyEntitiesByType(Player.class, mob.getLocation(), waveDistance, waveDistance, waveDistance).stream()
                .filter(player -> !player.equals(owner))
                .findFirst()
                // check that the player was not waved at recently
                .filter(player -> !player.equals(waveTarget))
                .orElse(null);

        return waveTarget != null;
    }

    @Override
    public void start() {
        animationHandler.playAnimation("wave", 0, 0, 1, false);
        waveTimer = waveDurationTicks;

        // Make pet look at the player they're waving to
        if (waveTarget != null) {
            final Mob mob = petInstance.getMob();
            mob.lookAt(waveTarget);
        }
    }

    @Override
    public void tick() {
        waveTimer--;

        // Continue looking at wave target during animation
        if (waveTarget != null && waveTarget.isOnline()) {
            final Mob mob = petInstance.getMob();
            mob.lookAt(waveTarget);
        }
    }

    @Override
    public void stop() {
        animationHandler.stopAnimation("wave");
        waveTarget = null;
    }

    @Override
    public boolean shouldStayActive() {
        // Continue waving until timer runs out
        return waveTimer > 0 && waveTarget != null && waveTarget.isOnline();
    }

    @Override
    public @NotNull GoalKey<@NotNull Mob> getKey() {
        return GoalKey.of(Mob.class, new NamespacedKey(MLPSkyblock.INSTANCE, "pet_wave_goal"));
    }

    @Override
    public @NotNull EnumSet<GoalType> getTypes() {
        return EnumSet.of(GoalType.LOOK);
    }
}