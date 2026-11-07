package com.planetrealms.skyblock.crate.model;

import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.crate.config.CrateConfig;
import com.planetrealms.skyblock.crate.config.CrateHologramConfig;
import com.planetrealms.skyblock.crate.config.CrateInteractionConfig;
import com.planetrealms.skyblock.entity.ModelEngineMob;
import com.planetrealms.toolkit.task.Tasks;
import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.events.ModelRegistrationEvent;
import com.ticxo.modelengine.api.generator.ModelGenerator;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.event.world.WorldLoadEvent;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
public class CrateModelManager implements Listener {
    private final Map<UUID, SpawnedCrate> models = new HashMap<>();
    private final Set<ChunkTicket> chunkTickets = new HashSet<>();

    private boolean serverLoaded;

    @EventHandler
    private void onServerLoad(ServerLoadEvent event) {
        this.serverLoaded = true;
        this.reload();
    }

    @EventHandler
    private void onWorldLoad(WorldLoadEvent event) {
        if (this.serverLoaded)
            this.spawnWorld(event.getWorld());
    }

    @EventHandler
    private void onModelRegistration(ModelRegistrationEvent event) {
        if (event.getPhase() != ModelGenerator.Phase.POST_IMPORT)
            return;

        // ModelEngine may import models after ServerLoadEvent; spawn when blueprints exist.
        INSTANCE.getTaskScheduler().schedule(Tasks.later(INSTANCE, 1L, _ -> this.reload()));
    }

    public void reload() {
        this.removeAll();

        for (final CrateConfig crate : INSTANCE.getCrateConfigManager().getValues()) {
            if (crate.getModelId() == null || crate.getModelId().isBlank() || crate.getLocations() == null)
                continue;

            for (final LocationData location : crate.getLocations()) {
                final World world = Bukkit.getWorld(location.worldName());
                if (world == null) {
                    DEBUG_LOGGER.warn(
                            DebugSourceImpl.CONFIG,
                            "Cannot spawn crate " + crate.getId() + " in unloaded world " + location.worldName()
                    );
                    continue;
                }

                this.spawnConfigured(crate, location, world);
            }
        }
    }

    private void spawnWorld(World world) {
        for (final CrateConfig crate : INSTANCE.getCrateConfigManager().getValues()) {
            if (crate.getModelId() == null || crate.getModelId().isBlank() || crate.getLocations() == null)
                continue;

            for (final LocationData location : crate.getLocations())
                if (world.getName().equals(location.worldName()))
                    this.spawnConfigured(crate, location, world);
        }
    }

    private void spawnConfigured(CrateConfig crate, LocationData location, World world) {
        if (this.models.values().stream().anyMatch(spawned ->
                spawned.crateId().equals(crate.getId()) && spawned.location().equals(location)
        ))
            return;

        final int chunkX = Math.floorDiv((int) Math.floor(location.x()), 16);
        final int chunkZ = Math.floorDiv((int) Math.floor(location.z()), 16);
        final ChunkTicket ticket = new ChunkTicket(world, chunkX, chunkZ);
        if (this.chunkTickets.add(ticket))
            world.addPluginChunkTicket(chunkX, chunkZ, INSTANCE);

        final Location spawn = new Location(
                world,
                location.x(),
                location.y(),
                location.z(),
                location.yaw(),
                location.pitch()
        );
        this.spawn(crate, location, spawn);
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
            final ActiveModel model = ModelEngineAPI.createActiveModel(crate.getModelId());
            if (model == null)
                throw new IllegalArgumentException("Unknown ModelEngine model: " + crate.getModelId());

            entity.addModel(model, true);

            final CrateInteractionConfig dimensions = crate.getInteraction() == null
                    ? new CrateInteractionConfig(1.75f, 1.75f)
                    : crate.getInteraction();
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

            final CrateHologramConfig config = crate.getHologram();
            if (config != null && config.lines() != null && !config.lines().isEmpty()) {
                hologram = new CrateHologram(crate, config, location);
                hologram.show(CrateHologram.POOL);
            }
            this.models.put(interaction.getUniqueId(), new SpawnedCrate(crate.getId(), data, mob, model, interaction, hologram));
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
                    "Failed to spawn crate model " + crate.getId(),
                    exception
            );
        }
    }

    public @Nullable CrateConfig getCrate(Interaction interaction) {
        final SpawnedCrate spawned = this.models.get(interaction.getUniqueId());
        return spawned == null ? null : INSTANCE.getCrateConfigManager().get(spawned.crateId());
    }

    public void refreshHolograms(Player player) {
        for (final SpawnedCrate spawned : this.models.values())
            if (spawned.hologram() != null)
                spawned.hologram().update(player);
    }

    public void removeAll() {
        for (final SpawnedCrate spawned : this.models.values())
            this.remove(spawned);
        this.models.clear();

        for (final ChunkTicket ticket : this.chunkTickets)
            ticket.world().removePluginChunkTicket(ticket.x(), ticket.z(), INSTANCE);
        this.chunkTickets.clear();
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

    private record SpawnedCrate(
            String crateId,
            LocationData location,
            Mob mob,
            ActiveModel model,
            Interaction interaction,
            @Nullable CrateHologram hologram
    ) {
    }

    private record ChunkTicket(World world, int x, int z) {
    }
}
