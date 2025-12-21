package gg.mylittleplanet.skyblock.player.fishing.task.caught;

import gg.mylittleplanet.toolkit.task.TaskContext;
import io.papermc.paper.entity.TeleportFlag;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.FishHook;
import org.jetbrains.annotations.NotNull;

public class FishCatchState {
    private static final int DRAG_DURATION = 8;
    private static final int REEL_WINDOW = 20;
    private static final int RESET_DURATION = 12;
    private static final double DRAG_DEPTH = 0.25;
    
    private enum Phase { DRAG_DOWN, REEL_WINDOW, MISSED_RESET, SUCCESS }
    
    private Phase currentPhase = Phase.DRAG_DOWN;
    private double dragTargetY;
    private boolean playerReeled = false;
    private final double baseY;
    
    public FishCatchState(double baseY) {
        this.baseY = baseY;
        this.dragTargetY = baseY - DRAG_DEPTH;
    }
    
    public void reset() {
        this.currentPhase = Phase.DRAG_DOWN;
        this.playerReeled = false;
    }
    
    public void update(int stateTicks,
                       @NotNull Location loc,
                       @NotNull World world,
                       @NotNull TaskContext context,
                       @NotNull FishHook hook,
                       @NotNull ArmorStand carrier) {
        switch (this.currentPhase) {
            case DRAG_DOWN -> this.handleDragDown(stateTicks, loc, world, carrier);
            case REEL_WINDOW -> this.handleReelWindow(stateTicks, loc, world, carrier, hook);
            case MISSED_RESET -> this.handleReset(stateTicks, loc, world, carrier, context);
            case SUCCESS -> {
                this.handleSuccess(loc, world, carrier);
                context.cancel();
            }
        }
    }
    
    private void handleDragDown(int ticks, @NotNull Location loc, @NotNull World world, @NotNull ArmorStand carrier) {
        final double progress = (double) ticks / DRAG_DURATION;
        final double targetY = this.baseY - DRAG_DEPTH * Math.min(1.0, progress);
        final double newY = loc.getY() + (targetY - loc.getY()) * 0.4;
        
        loc.setY(newY);
        carrier.teleport(loc, TeleportFlag.EntityState.RETAIN_PASSENGERS);
        
        // TODO: spawnStruggleParticles(world, loc);
        
        if (ticks >= DRAG_DURATION) {
            this.currentPhase = Phase.REEL_WINDOW;
            // FIXME wtf
          //  this.playerReeled = hook.getLocation().getY() < this.baseY - 0.1;
        }
    }
    
    private void handleReelWindow(int ticks, @NotNull Location loc, @NotNull World world, 
                                 @NotNull ArmorStand carrier, @NotNull FishHook hook) {
        loc.setY(this.dragTargetY + Math.sin(ticks * 0.4) * 0.03);
        carrier.teleport(loc, TeleportFlag.EntityState.RETAIN_PASSENGERS);
        
        // TODO: spawnStruggleParticles(world, loc);
        // TODO: checkPlayerReel(hook);
        
        if (ticks >= REEL_WINDOW) {
            this.currentPhase = this.playerReeled ? Phase.SUCCESS : Phase.MISSED_RESET;
        }
    }
    
    private void handleReset(int ticks, @NotNull Location loc, @NotNull World world, 
                            @NotNull ArmorStand carrier, @NotNull TaskContext context) {
        final double progress = (double) ticks / RESET_DURATION;
        final double targetY = this.baseY;
        final double newY = loc.getY() + (targetY - loc.getY()) * 0.5;
        
        loc.setY(newY);
        carrier.teleport(loc, TeleportFlag.EntityState.RETAIN_PASSENGERS);
        
        // TODO: spawnResetParticles(world, loc);
        
        if (ticks >= RESET_DURATION) {
            context.cancel();
        }
    }
    
    private void handleSuccess(@NotNull Location loc, @NotNull World world, @NotNull ArmorStand carrier) {
        // TODO: spawnSuccessParticles(world, loc);
        carrier.remove();
    }
}
