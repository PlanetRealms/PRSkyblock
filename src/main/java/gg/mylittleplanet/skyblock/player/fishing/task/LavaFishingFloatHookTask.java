package gg.mylittleplanet.skyblock.player.fishing.task;

import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.FishHook;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

public class LavaFishingFloatHookTask extends AbstractTask {

    private final @NotNull FishHook fishHook;
    private ArmorStand tempEntity;

    public LavaFishingFloatHookTask(@NotNull JavaPlugin plugin,
                                    @NotNull FishHook fishHook) {
        super(plugin);
        this.fishHook = fishHook;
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
        return fishHook.isValid();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        Location location = fishHook.getLocation();

        // Check if hook is in or touching lava
        if (fishHook.isInLava() || location.getBlock().getType() == Material.LAVA) {
            // Apply floating velocity - slows horizontal, gently pushes up
            Vector previousVector = fishHook.getVelocity();
            fishHook.setVelocity(new Vector(
                    previousVector.getX() * 0.6,
                    Math.min(0.1, Math.max(-0.1, previousVector.getY() + 0.07)),
                    previousVector.getZ() * 0.6
            ));
        } else {
            // Hook is above lava surface - anchor it with temp entity
            if (tempEntity == null || !tempEntity.isValid()) {
                createTempEntity(location);
            }
        }
    }

    private void createTempEntity(Location location) {
        // Remove old one if exists
        if (tempEntity != null && tempEntity.isValid()) {
            tempEntity.remove();
        }

        // Spawn invisible armor stand below the hook
        tempEntity = location.getWorld().spawn(
                location.clone().subtract(0, 1, 0),
                ArmorStand.class,
                stand -> {
                    stand.setInvisible(true);
                    stand.setVisible(false);
                    stand.setCollidable(false);
                    stand.setInvulnerable(true);
                    stand.setSmall(true);
                    stand.setGravity(false);
                    stand.setMarker(true);
                }
        );

        // This is the key - makes hook act like it caught something
        fishHook.setHookedEntity(tempEntity);
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        if (tempEntity != null && tempEntity.isValid()) {
            tempEntity.remove();
        }
    }
}