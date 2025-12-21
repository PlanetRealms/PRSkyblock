package gg.mylittleplanet.skyblock.player.fishing.task;

import gg.mylittleplanet.skyblock.player.fishing.task.bite.LavaFishingBiteTask;
import gg.mylittleplanet.skyblock.player.fishing.task.bite.LavaFishingBiteTask.FishType;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import io.papermc.paper.entity.TeleportFlag;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.FishHook;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

// FIXME if failed reset the wait time and start over again
public class LavaFishCatchTask extends AbstractTask {
    private final @NotNull FishHook fishHook;
    private final @NotNull ArmorStand carrier;
    private final double baseY;
    private final @NotNull FishType fishType;

    private enum State {
        DRAG_DOWN, REEL_WINDOW, MISSED_RESET, SUCCESS
    }

    private State currentState = State.DRAG_DOWN;
    private int stateTicks = 0;
    private double dragTargetY;
    private boolean playerReeled = false;

    private static final Random RANDOM = new Random();
    private static final int DRAG_DURATION = 8; // 0.4s quick tug
    private static final int REEL_WINDOW = 20;  // 1s to react
    private static final int RESET_DURATION = 12; // 0.6s back up
    private static final double DRAG_DEPTH = 0.25; // blocks down

    public LavaFishCatchTask(@NotNull JavaPlugin plugin, @NotNull FishHook fishHook, @NotNull ArmorStand carrier, double baseY, @NotNull FishType fishType) {
        super(plugin);
        this.fishHook = fishHook;
        this.carrier = carrier;
        this.baseY = baseY;
        this.fishType = fishType;
        this.dragTargetY = baseY - DRAG_DEPTH;
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .continueCondition(this::isValid)
                .interval(1L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    private boolean isValid() {
        return fishHook.isValid() && carrier.isValid();
    }

    @Override
    public void onStart(@NotNull TaskContext context) {
        // Dramatic bite sound and particles
        World world = carrier.getWorld();
        if (world != null) {
            spawnBiteParticles(world, carrier.getLocation());
        }
        currentState = State.DRAG_DOWN;
        stateTicks = 0;
        playerReeled = false;
    }

    private void spawnBiteParticles(World world, Location loc) {
        if (fishType == FishType.LAVA) {
            world.spawnParticle(Particle.LAVA, loc, 8, 0.15, 0.05, 0.15, 0.03);
            world.playSound(loc, Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 0.8f, 0.7f);
        } else {
            world.spawnParticle(Particle.SPLASH, loc, 12, 0.20, 0.10, 0.20, 0.02);
            world.spawnParticle(Particle.BUBBLE_COLUMN_UP, loc, 6, 0.15, 0.10, 0.15, 0.03);
            world.playSound(loc, Sound.ENTITY_FISHING_BOBBER_SPLASH, 1.0f, 0.8f);
        }
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        if (!isValid()) {
            taskContext.cancel();
            return;
        }

        // Keep fire-free for lava fish
        if (fishType == FishType.LAVA) {
            fishHook.setFireTicks(0);
            carrier.setFireTicks(0);
        }

        World world = carrier.getWorld();
        if (world == null) return;

        Location currentLoc = carrier.getLocation();
        double currentY = currentLoc.getY();

        switch (currentState) {
            case DRAG_DOWN -> handleDragDown(world, currentLoc, currentY);
            case REEL_WINDOW -> handleReelWindow(world, currentLoc);
            case MISSED_RESET -> handleReset(taskContext, world, currentLoc, currentY);
            case SUCCESS -> {
                handleSuccess(world, currentLoc);
                taskContext.cancel();
            }
        }
    }

    private void handleDragDown(World world, Location currentLoc, double currentY) {
        stateTicks++;

        // Smooth downward pull
        double progress = (double) stateTicks / DRAG_DURATION;
        double targetY = baseY - DRAG_DEPTH * Math.min(1.0, progress);
        double newY = currentY + (targetY - currentY) * 0.4; // Smooth lerp

        currentLoc.setY(newY);
        carrier.teleport(currentLoc, TeleportFlag.EntityState.RETAIN_PASSENGERS);

        // Struggle particles + sound
        spawnStruggleParticles(world, currentLoc);

        if (stateTicks >= DRAG_DURATION) {
            currentState = State.REEL_WINDOW;
            stateTicks = 0;
            // Check if player already reeling during drag
            playerReeled = fishHook.getLocation().getY() < baseY - 0.1;
        }
    }

    private void spawnStruggleParticles(World world, Location loc) {
        world.spawnParticle(Particle.BUBBLE_POP, loc, 2, 0.10, 0.05, 0.10, 0.0);

        if (fishType == FishType.LAVA) {
            world.spawnParticle(Particle.DRIPPING_LAVA, loc, 3, 0.08, 0.03, 0.08, 0.02);
            if (RANDOM.nextFloat() < 0.3f) {
                world.playSound(loc, Sound.BLOCK_LAVA_POP, 0.4f, 0.6f + RANDOM.nextFloat() * 0.2f);
            }
        } else {
            world.spawnParticle(Particle.DRIPPING_WATER, loc, 3, 0.08, 0.03, 0.08, 0.02);
            if (RANDOM.nextFloat() < 0.3f) {
                world.playSound(loc, Sound.ENTITY_FISH_SWIM, 0.4f, 1.0f + RANDOM.nextFloat() * 0.2f);
            }
        }
    }

    private void handleReelWindow(World world, Location currentLoc) {
        stateTicks++;

        // Hold at depth with struggle
        currentLoc.setY(dragTargetY + Math.sin(stateTicks * 0.4) * 0.03);
        carrier.teleport(currentLoc, TeleportFlag.EntityState.RETAIN_PASSENGERS);

        spawnStruggleParticles(world, currentLoc);

        // Check player interaction every tick
        checkPlayerReel(currentLoc);

        if (stateTicks >= REEL_WINDOW) {
            if (!playerReeled) {
                currentState = State.MISSED_RESET;
                stateTicks = 0;
            } else {
                currentState = State.SUCCESS;
            }
        }
    }

    private void handleReset(TaskContext taskContext, World world, Location currentLoc, double currentY) {
        stateTicks++;

        // Smooth return to surface
        double progress = (double) stateTicks / RESET_DURATION;
        double targetY = baseY;
        double newY = currentY + (targetY - currentY) * 0.5;
        currentLoc.setY(newY);
        carrier.teleport(currentLoc, TeleportFlag.EntityState.RETAIN_PASSENGERS);

        // Disappointed particles
        if (fishType == FishType.LAVA) {
            world.spawnParticle(Particle.SMOKE, currentLoc, 2, 0.12, 0.08, 0.12, 0.01);
        } else {
            world.spawnParticle(Particle.BUBBLE, currentLoc, 2, 0.12, 0.08, 0.12, 0.0);
        }

        if (stateTicks >= RESET_DURATION) {
            taskContext.cancel(); // Missed, restart bite cycle externally
        }
    }

    private void handleSuccess(World world, Location currentLoc) {
        // Success explosion of particles
        if (fishType == FishType.LAVA) {
            world.spawnParticle(Particle.LAVA, currentLoc, 15, 0.25, 0.15, 0.25, 0.05);
            world.spawnParticle(Particle.FIREWORK, currentLoc, 8, 0.20, 0.20, 0.20, 0.1);
            world.playSound(currentLoc, Sound.ENTITY_PLAYER_LEVELUP, 0.6f, 1.2f);
        } else {
            world.spawnParticle(Particle.SPLASH, currentLoc, 20, 0.30, 0.20, 0.30, 0.03);
            world.spawnParticle(Particle.FIREWORK, currentLoc, 8, 0.20, 0.20, 0.20, 0.1);
            world.playSound(currentLoc, Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.4f);
            world.playSound(currentLoc, Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 1.0f, 1.0f);
        }

        // Trigger fish catch externally (you'll need to integrate with main fishing logic)
        // e.g., fishHook.getShooter().sendMessage("Fish caught!");
        carrier.remove();
        fishHook.remove();
    }

    private void checkPlayerReel(Location bobberLoc) {
        // Detect right-click (reeling) by player
        // Note: This needs proper player interaction detection from your main fishing system
        // For now, simplistic Y-velocity check as proxy
//        if (fishHook.getVelocity().getY() < -0.1) {
//            playerReeled = true;
//        }

        // TODO: Replace with actual player right-click detection on fishing rod
        // You might need to track the player who cast this hook and check their action
    }
}
