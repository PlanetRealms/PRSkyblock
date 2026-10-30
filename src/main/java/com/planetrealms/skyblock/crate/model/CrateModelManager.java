package com.planetrealms.skyblock.crate.model;

import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.skyblock.crate.config.CrateConfig;
import com.planetrealms.skyblock.entity.ModelEngineMob;
import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Pig;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class CrateModelManager {
    private final Map<ActiveModel, SpawnedCrate> models = new HashMap<>();

    public void reload() {
        this.removeAll();
        for (final World world : Bukkit.getWorlds())
            this.spawnForWorld(world);
    }

    public void spawnForWorld(@NotNull World world) {
        for (final Chunk chunk : world.getLoadedChunks())
            this.spawnForChunk(chunk);
    }

    public void spawnForChunk(@NotNull Chunk chunk) {
        final World world = chunk.getWorld();
        for (final CrateConfig crate : INSTANCE.getCrateConfigManager().getValues()) {
            if (crate.modelId() == null || crate.modelId().isBlank() || crate.locations() == null)
                continue;

            for (final LocationData location : crate.locations()) {
                if (!world.getName().equals(location.worldName())
                        || Math.floorDiv((int) Math.floor(location.x()), 16) != chunk.getX()
                        || Math.floorDiv((int) Math.floor(location.z()), 16) != chunk.getZ())
                    continue;

                if (this.models.values().stream().anyMatch(spawned ->
                        spawned.crateId().equals(crate.id()) && spawned.location().equals(location)))
                    continue;

                final Location spawn = new Location(world, location.x(), location.y(), location.z(), location.yaw(), location.pitch());
                this.spawn(crate, location, spawn);
            }
        }
    }

    private void spawn(@NotNull CrateConfig crate, @NotNull LocationData data, @NotNull Location location) {
        final Mob mob = ModelEngineMob.newEntity(location.getWorld(), location, Pig.class, entity -> {
            entity.setAI(false);
            entity.setAgeLock(true);
            entity.setBaby();
            entity.setInvulnerable(true);
            entity.setSilent(true);
            entity.setInvisible(true);
            entity.setCollidable(false);
            entity.setRemoveWhenFarAway(false);
            entity.setGravity(false);
            entity.setPersistent(false);
        });

        ModeledEntity entity = null;
        try {
            entity = ModelEngineAPI.createModeledEntity(mob);
            final ActiveModel model = ModelEngineAPI.createActiveModel(crate.modelId());
            if (model == null)
                throw new IllegalArgumentException("Unknown ModelEngine model: " + crate.modelId());

            entity.addModel(model, true);
            this.models.put(model, new SpawnedCrate(crate.id(), data, mob, model));
        } catch (RuntimeException exception) {
            if (entity != null)
                entity.destroy();
            mob.remove();
            ModelEngineMob.unregisterEntity(mob);
            INSTANCE.getLogger().log(Level.SEVERE, "Failed to spawn crate model " + crate.id(), exception);
        }
    }

    public @Nullable CrateConfig getCrate(@NotNull ActiveModel model) {
        final SpawnedCrate spawned = this.models.get(model);
        return spawned == null ? null : INSTANCE.getCrateConfigManager().get(spawned.crateId());
    }

    public void removeForChunk(@NotNull Chunk chunk) {
        this.models.values().removeIf(spawned -> {
            if (!spawned.mob().getWorld().equals(chunk.getWorld())
                    || Math.floorDiv((int) Math.floor(spawned.location().x()), 16) != chunk.getX()
                    || Math.floorDiv((int) Math.floor(spawned.location().z()), 16) != chunk.getZ())
                return false;

            this.remove(spawned);
            return true;
        });
    }

    public void removeForWorld(@NotNull World world) {
        this.models.values().removeIf(spawned -> {
            if (!spawned.mob().getWorld().equals(world))
                return false;
            this.remove(spawned);
            return true;
        });
    }

    public void removeAll() {
        for (final SpawnedCrate spawned : this.models.values())
            this.remove(spawned);
        this.models.clear();
    }

    private void remove(@NotNull SpawnedCrate spawned) {
        if (spawned.model().getModeledEntity() != null)
            spawned.model().getModeledEntity().destroy();
        spawned.mob().remove();
        ModelEngineMob.unregisterEntity(spawned.mob());
    }

    private record SpawnedCrate(String crateId, LocationData location, Mob mob, ActiveModel model) {
    }
}
