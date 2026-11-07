package com.planetrealms.skyblock.crate.model;

import com.planetrealms.commons.data.DataMapManager;
import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.crate.config.CrateConfig;
import com.planetrealms.skyblock.crate.config.CrateHologramConfig;
import com.planetrealms.skyblock.crate.config.CrateInteractionConfig;
import com.planetrealms.skyblock.entity.ModelEngineMob;
import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
public class CrateModelManager extends DataMapManager<UUID, CrateModelManager.SpawnedCrate> {

    public void respawn() {
        this.removeAll();

        for (final CrateConfig crate : INSTANCE.getCrateConfigManager().getValues()) {
            for (final LocationData location : crate.locations()) {
                final World world = Bukkit.getWorld(location.worldName());
                if (world == null) {
                    DEBUG_LOGGER.warn(
                            DebugSourceImpl.CONFIG,
                            "Cannot spawn crate " + crate.id()
                                    + " in unloaded world " + location.worldName()
                    );
                    continue;
                }

                if (world.isChunkLoaded(chunkX(location), chunkZ(location)))
                    this.spawn(crate, location, toLocation(world, location));
            }
        }
    }

    public boolean hasCrateInChunk(World world, int chunkX, int chunkZ) {
        for (final CrateConfig crate : INSTANCE.getCrateConfigManager().getValues())
            for (final LocationData location : crate.locations())
                if (inChunk(location, world, chunkX, chunkZ))
                    return true;

        return false;
    }

    // Crate entities are intentionally not saved to disk, so they must be restored
    // whenever their chunk is loaded again.
    public void spawnLoadedChunk(World world, int chunkX, int chunkZ) {
        if (!world.isChunkLoaded(chunkX, chunkZ))
            return;

        for (final CrateConfig crate : INSTANCE.getCrateConfigManager().getValues()) {
            for (final LocationData location : crate.locations()) {
                if (!inChunk(location, world, chunkX, chunkZ))
                    continue;

                boolean spawned = false;
                for (final SpawnedCrate existing : this.getValues()) {
                    if (!existing.crateId().equals(crate.id()) || !existing.location().equals(location))
                        continue;

                    if (existing.mob().isValid() && existing.interaction().isValid()) {
                        spawned = true;
                    } else {
                        this.remove(existing);
                        this.remove(existing.interaction().getUniqueId());
                    }
                }

                if (!spawned)
                    this.spawn(crate, location, toLocation(world, location));
            }
        }
    }

    public void unloadChunk(World world, int chunkX, int chunkZ) {
        for (final SpawnedCrate spawned : this.getValues()) {
            if (!inChunk(spawned.location(), world, chunkX, chunkZ))
                continue;

            this.remove(spawned);
            this.remove(spawned.interaction().getUniqueId());
        }
    }

    private static Location toLocation(World world, LocationData location) {
        return new Location(
                world,
                location.x(),
                location.y(),
                location.z(),
                location.yaw(),
                location.pitch()
        );
    }

    private static boolean inChunk(LocationData location, World world, int chunkX, int chunkZ) {
        return location.worldName().equals(world.getName())
                && chunkX(location) == chunkX
                && chunkZ(location) == chunkZ;
    }

    private static int chunkX(LocationData location) {
        return ((int) Math.floor(location.x())) >> 4;
    }

    private static int chunkZ(LocationData location) {
        return ((int) Math.floor(location.z())) >> 4;
    }

    private void spawn(CrateConfig crate, LocationData data, Location location) {
        final Mob mob = ModelEngineMob.newEntity(
                location.getWorld(),
                location,
                Pig.class,
                entity -> {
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
                }
        );

        ModeledEntity entity = null;
        CrateHologram hologram = null;
        Interaction interaction = null;
        try {
            entity = ModelEngineAPI.createModeledEntity(mob);
            final ActiveModel model = ModelEngineAPI.createActiveModel(crate.modelId());
            if (model == null)
                throw new IllegalArgumentException(
                        "Unknown ModelEngine model: " + crate.modelId()
                );

            entity.addModel(model, true);

            final CrateInteractionConfig dimensions = crate.interaction() == null
                    ? new CrateInteractionConfig(1.75f, 1.75f)
                    : crate.interaction();

            interaction = location.getWorld().spawn(
                    location,
                    Interaction.class,
                    hitbox -> {
                        hitbox.setInteractionWidth(dimensions.width());
                        hitbox.setInteractionHeight(dimensions.height());
                        hitbox.setResponsive(true);
                        hitbox.setPersistent(false);
                    }
            );

            final CrateHologramConfig config = crate.hologram();
            if (config != null && config.lines() != null && !config.lines().isEmpty()) {
                hologram = new CrateHologram(crate, config, location);
                hologram.show(CrateHologram.POOL);
            }

            this.add(
                    interaction.getUniqueId(),
                    new SpawnedCrate(crate.id(), data, mob, model, interaction, hologram)
            );
        } catch (RuntimeException exception) {
            if (interaction != null)
                interaction.remove();
            if (hologram != null)
                hologram.kill();
            if (entity != null)
                entity.destroy();
            mob.remove();
            ModelEngineMob.unregisterEntity(mob);
            DEBUG_LOGGER.error(
                    DebugSourceImpl.CONFIG,
                    "Failed to spawn crate model " + crate.id(),
                    exception
            );
        }
    }

    public @Nullable CrateConfig getCrate(Interaction interaction) {
        final SpawnedCrate spawned = this.get(interaction.getUniqueId());
        return spawned == null
                ? null
                : INSTANCE.getCrateConfigManager().get(spawned.crateId());
    }

    public void refreshHolograms(Player player) {
        for (final SpawnedCrate spawned : this.getValues())
            if (spawned.hologram() != null)
                spawned.hologram().update(player);
    }

    public void removeAll() {
        for (final SpawnedCrate spawned : this.getValues())
            this.remove(spawned);
        this.clear();
    }

    private void remove(SpawnedCrate spawned) {
        spawned.interaction().remove();
        if (spawned.hologram() != null)
            spawned.hologram().kill();
        if (spawned.model().getModeledEntity() != null)
            spawned.model().getModeledEntity().destroy();
        spawned.mob().remove();
        ModelEngineMob.unregisterEntity(spawned.mob());
    }

    record SpawnedCrate(
            String crateId,
            LocationData location,
            Mob mob,
            ActiveModel model,
            Interaction interaction,
            @Nullable CrateHologram hologram
    ) {
    }
}
