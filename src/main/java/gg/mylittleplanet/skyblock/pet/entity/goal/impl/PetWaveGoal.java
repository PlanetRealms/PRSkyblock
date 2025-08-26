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
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PetWaveGoal implements Goal<@NotNull Mob> {
    private final @NotNull PlayerPetInstance petInstance;
    private final @NotNull AnimationHandler animationHandler;
    private final double waveDistance;
    private final int waveDurationTicks;
    private boolean hasWavedOnSpawn = false;

    private int waveTimer = 0;
    private Player waveTarget = null;
    private static final int WAVE_COOLDOWN_TICKS = 100;
    private final Map<UUID, Long> lastWaveTimes = new HashMap<>();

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
        final long currentTime = System.currentTimeMillis();
        waveTarget = mob.getWorld().getNearbyEntitiesByType(Player.class, mob.getLocation(), waveDistance, waveDistance, waveDistance).stream()
                .filter(player -> !player.equals(owner))
                .filter(player -> {
                    // Check if we've recently waved at this player
                    Long lastWaveTime = lastWaveTimes.get(player.getUniqueId());
                    return lastWaveTime == null || (currentTime - lastWaveTime) > (WAVE_COOLDOWN_TICKS * 50); // Convert ticks to ms
                })
                .findFirst()
                .orElse(null);

        return waveTarget != null;
    }

    @Override
    public void start() {
        waveTimer = waveDurationTicks;

        // Make pet look at the player they're waving to
        if (waveTarget != null) {
            final Mob mob = petInstance.getMob();
            System.out.println("LOOK AT TARGET START");
            mob.lookAt(waveTarget);
            animationHandler.playAnimation("wave", 0, 0, 1, false);
            // Record this wave
            lastWaveTimes.put(waveTarget.getUniqueId(), System.currentTimeMillis());
        }
    }

    @Override
    public void tick() {
        waveTimer--;

        // Continue looking at wave target during animation
        if (waveTarget != null && waveTarget.isOnline()) {
            final Mob mob = petInstance.getMob();
            System.out.println("LOOK AT TARGET TICK");
            mob.lookAt(waveTarget);
        }
    }

    @Override
    public void stop() {
        animationHandler.stopAnimation("wave");
        waveTarget = null;

        // Look back at owner when done waving
        final Player owner = petInstance.getPlayer().getOnlinePlayer();
        if (owner != null && owner.isOnline()) {
            final Mob mob = petInstance.getMob();
            System.out.println("LOOK AT OWNER");
            mob.lookAt(owner);
        }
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