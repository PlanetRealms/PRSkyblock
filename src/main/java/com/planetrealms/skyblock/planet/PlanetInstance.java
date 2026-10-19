package com.planetrealms.skyblock.planet;

import com.google.common.collect.Sets;
import com.infernalsuite.asp.api.world.SlimeWorldInstance;
import com.planetrealms.skyblock.planet.listener.PlanetBoundingBoxBlockLimiter;
import com.planetrealms.skyblock.planet.listener.PlanetPlayerOwnedBlockTracker;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetShutdownEvent;
import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.function.operation.Operation;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.session.ClipboardHolder;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.config.PlanetConfig;
import com.planetrealms.skyblock.planet.crops.CropType;
import com.planetrealms.skyblock.planet.crops.PlanetCrop;
import com.planetrealms.skyblock.planet.crops.PlanetCropInstance;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.ore_generator.PlanetOreGenerator;
import com.planetrealms.skyblock.planet.ore_generator.PlanetOreGeneratorInstance;
import com.planetrealms.skyblock.planet.spawners.PlanetSpawner;
import com.planetrealms.skyblock.planet.spawners.PlanetSpawnerInstance;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgrade;
import com.planetrealms.skyblock.planet.upgrade.impl.level.PlanetLevelUpgrade;
import com.planetrealms.skyblock.planet.upgrade.impl.level.PlanetLevelUpgradeConfig;
import com.planetrealms.skyblock.player.pet.egg.PetEgg;
import com.planetrealms.skyblock.player.pet.egg.PetEggInstance;
import com.planetrealms.skyblock.player.tp.PlayerTeleportManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.task.id.IDTaskScheduler;
import com.planetrealms.toolkit.utils.LocationDataParser;
import lombok.Getter;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Collections;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Manages a loaded, active planet world instance, handling runtime entities like crops, spawners,
 * ore generators, and pet eggs during player visits.
 *
 * <p>This is <em>not</em> persisted; it wraps {@link PlanetData} and activates/deactivates features
 * on load/shutdown. No remote synchronization needed—all state syncs via {@link PlanetData} updates.</p>
 *
 * <p><strong>Local Only:</strong> All fields use direct access or Lombok getters (no manual setters/remote events),
 * as this class exists only on the hosting server. Collections return unmodifiable views for safety.</p>
 *
 * @see PlanetData
 */
public class PlanetInstance {
    private static final PlayerTeleportManager TELEPORT_MANAGER = INSTANCE.getPlayerTeleportManager();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();

    @Getter
    private final long initTime = System.currentTimeMillis();
    @Getter
    private final @NotNull SlimeWorldInstance worldInstance;
    // is not the instance here because the instance can be invalided from the cache,
    // so we want to always get the planet data from the manager
    @Getter
    private final @NotNull UUID planetId;
    @Getter
    private final @NotNull IDTaskScheduler planetScheduler = new IDTaskScheduler();
    private final @NotNull Set<@NotNull PetEggInstance> spawnedPetEggs = Sets.newConcurrentHashSet();
    private final @NotNull Set<@NotNull PlanetOreGeneratorInstance> activeOreGenerators = Sets.newConcurrentHashSet();
    private final @NotNull Set<@NotNull Block> playerOwnedBlocks = Sets.newConcurrentHashSet();
    private final @NotNull Set<@NotNull PlanetSpawnerInstance> activeSpawners = Sets.newConcurrentHashSet();
    private final @NotNull Set<@NotNull PlanetCropInstance> activeCrops = Sets.newConcurrentHashSet();
    private final @NotNull Set<@NotNull UUID> onlineMembers = Sets.newConcurrentHashSet();
    @Getter
    private @NotNull BoundingBox regionBox;
    @Getter
    private int remainingCropTicks;
    /**
     * Fallback actions executed when a planet shuts down before a scheduled action can complete.
     *
     * <p>Use this set to register small, non-blocking cleanup or compensation tasks that must run if
     * the planet is shut down while a delayed or asynchronous action is still pending.</p>
     *
     * <p>Behavior</p>
     * <ul>
     *   <li>The {@link PlanetInstance#shutdownSync()} method will iterate this set, execute each
     *       {@code Runnable}, and then clear the set.</li>
     *   <li>The set is thread-safe (a concurrent set) so membership checks and removals are safe,
     *       but callers should follow the recommended claim protocol below to avoid races or
     *       double-execution.</li>
     * </ul>
     *
     * <p>Recommended (race-safe) usage pattern</p>
     * <ul>
     *   <li>Add a fallback before scheduling a delayed/async task.</li>
     *   <li>When the delayed task runs, <em>remove</em> the fallback from the set to "claim" it.
     *       Only proceed if the removal succeeded; otherwise the fallback already ran during shutdown
     *       and the scheduled task should cancel itself.</li>
     * </ul>
     *
     * <pre>{@code
     * Runnable fallback = () -> {
     *     // short, non-blocking cleanup executed on shutdown
     * };
     *
     * planet.getShutdownFallbackActions().add(fallback);
     *
     * taskScheduler.schedule(Tasks.later(INSTANCE, 20, ctx -> {
     *     // Try to claim the fallback: proceed only if we successfully remove it.
     *     if (!planet.getShutdownFallbackActions().remove(fallback)) {
     *         // Shutdown already ran fallback — cancel this scheduled action.
     *         ctx.cancel();
     *         return;
     *     }
     *
     *     // Perform the intended action (we "won" the race).
     * }));
     * }</pre>
     *
     * <p>Guidelines</p>
     * <ul>
     *   <li>Keep fallback runnables short and non-blocking — they may execute during server shutdown.</li>
     *   <li>Avoid scheduling new long-running tasks from a fallback unless you know the server is not stopping.</li>
     * </ul>
     */
    @Getter
    private final @NotNull Set<@NotNull Runnable> shutdownFallbackActions = Sets.newConcurrentHashSet();

    private final @NotNull PlanetPlayerOwnedBlockTracker playerOwnedBlockTracker = new PlanetPlayerOwnedBlockTracker(this);
    private final @NotNull PlanetBoundingBoxBlockLimiter planetBoundingBoxBlockLimiter = new PlanetBoundingBoxBlockLimiter(this);

    public PlanetInstance(@NotNull SlimeWorldInstance worldInstance, @NotNull UUID planetId) {
        this.worldInstance = worldInstance;
        this.planetId = planetId;
        this.setRegionBox();
        this.onLoad();
    }

    public void removePetEggInstance(@NotNull PetEggInstance petEggInstance) {
        this.spawnedPetEggs.remove(petEggInstance);
    }

    /**
     * Spawns a pet egg instance on the planet. The egg should already be part of the planet data.
     *
     * @param petEgg The pet egg to spawn.
     * @throws IllegalStateException if the pet egg is not part of the planet data.
     */
    private void spawnPetEgg(@NotNull PetEgg petEgg) {
        if (!this.getPlanetData().getPetEggs().contains(petEgg))
            throw new IllegalStateException("Cannot spawn pet egg that is not part of the planet data");
        final PetEggInstance instance = PetEggInstance.newInstance(this, petEgg);
        spawnedPetEggs.add(instance);
    }

    /**
     * Adds a new pet egg to the planet, spawning it and adding it to the planet data.
     *
     * @param petEgg The pet egg to add.
     */
    public void addNewPetEgg(@NotNull PetEgg petEgg) {
        final PlanetData planetData = this.getPlanetData();
        planetData.addPetEgg(petEgg);

        this.spawnPetEgg(petEgg);
    }

    /**
     * Returns an unmodifiable view of spawned pet eggs.
     * Using Collections.unmodifiableSet avoids allocating new Set copies on every call during ticks/events.
     */
    @Unmodifiable
    public @NotNull Set<@NotNull PetEggInstance> getSpawnedPetEggs() {
        return Collections.unmodifiableSet(this.spawnedPetEggs);
    }

    /**
     * Adds a new ore generator to the planet, activating it and adding it to the planet data.
     *
     * @param generator The ore generator to add.
     */
    public void addNewGenerator(@NotNull PlanetOreGenerator generator) {
        final PlanetData planetData = this.getPlanetData();
        planetData.addOreGenerator(generator);

        this.activateGenerator(generator);
    }

    /**
     * Activates an existing ore generator on the planet. The generator should already be part of the planet data.
     *
     * @param generator The ore generator to activate.
     * @throws IllegalStateException if the ore generator is not part of the planet data.
     */
    private void activateGenerator(@NotNull PlanetOreGenerator generator) {
        if (!this.getPlanetData().getOreGenerators().contains(generator))
            throw new IllegalStateException("Cannot activate ore generator that is not part of the planet data");
        final PlanetOreGeneratorInstance instance = PlanetOreGeneratorInstance.newInstance(this, generator);
        this.activeOreGenerators.add(instance);
    }

    public void removeActiveOreGenerator(@NotNull PlanetOreGeneratorInstance generator) {
        this.activeOreGenerators.remove(generator);
    }

    /**
     * Returns an unmodifiable view of active ore generators.
     * Using Collections.unmodifiableSet avoids allocating new Set copies on every call during ticks/events.
     */
    @Unmodifiable
    public @NotNull Set<@NotNull PlanetOreGeneratorInstance> getActiveOreGenerators() {
        return Collections.unmodifiableSet(this.activeOreGenerators);
    }

    /**
     * Adds a new spawner to the planet, activating it and adding it to the planet data.
     *
     * @param planetSpawner The spawner to add.
     */
    public void addNewSpawner(@NotNull PlanetSpawner planetSpawner) {
        final PlanetData planetData = this.getPlanetData();
        planetData.addSpawner(planetSpawner);

        this.activateSpawner(planetSpawner);
    }

    /**
     * Activates an existing spawner on the planet. The spawner should already be part of the planet data.
     *
     * @param spawner The spawner to activate.
     * @throws IllegalStateException if the spawner is not part of the planet data.
     */
    public void activateSpawner(@NotNull PlanetSpawner spawner) {
        if (!this.getPlanetData().getSpawners().contains(spawner))
            throw new IllegalStateException("Cannot activate spawner that is not part of the planet data");
        final PlanetSpawnerInstance instance = PlanetSpawnerInstance.newInstance(this, spawner);
        this.activeSpawners.add(instance);
    }

    public void removeActiveSpawner(@NotNull PlanetSpawnerInstance spawner) {
        this.activeSpawners.remove(spawner);
    }

    /**
     * Returns an unmodifiable view of active spawners.
     * Using Collections.unmodifiableSet avoids allocating new Set copies on every call during ticks/events.
     */
    @Unmodifiable
    public @NotNull Set<@NotNull PlanetSpawnerInstance> getActiveSpawners() {
        return Collections.unmodifiableSet(this.activeSpawners);
    }

    /**
     * Activates an existing crop on the planet. The crop should already be part of the planet data.
     *
     * @param crop The crop to activate.
     * @throws IllegalStateException if the crop is not part of the planet data.
     */
    public @NotNull PlanetCropInstance activateCrop(@NotNull PlanetCrop crop) {
        if (!this.getPlanetData().getCrops().contains(crop))
            throw new IllegalStateException("Cannot activate crop that is not part of the planet data");
        final PlanetCropInstance instance = PlanetCropInstance.newInstance(this, crop);
        instance.initialize();
        this.activeCrops.add(instance);

        return instance;
    }

    /**
     * Adds a new crop to the planet, activating it and adding it to the planet data.
     *
     * @param block The block where the crop is planted.
     * @return The activated crop instance.
     */
    public @NotNull PlanetCropInstance addNewCrop(@NotNull Block block) {
        final CropType type = CropType.fromBlock(block);
        final LocationData locationData = LocationDataParser.fromBukkitLocation(block.getLocation());
        final PlanetCrop crop = new PlanetCrop(locationData, type);

        final PlanetData planetData = this.getPlanetData();
        planetData.addCrop(crop);

        return this.activateCrop(crop);
    }

    public void removeActiveCrop(@NotNull PlanetCropInstance crop) {
        this.activeCrops.remove(crop);
    }

    /**
     * Returns an unmodifiable view of active crops.
     * Using Collections.unmodifiableSet avoids allocating new Set copies on every call during ticks/events.
     */
    @Unmodifiable
    public @NotNull Set<@NotNull PlanetCropInstance> getActiveCrops() {
        return Collections.unmodifiableSet(this.activeCrops);
    }

    public void addPlayerOwnedBlock(@NotNull Block block) {
        this.getPlanetData().addPlayerOwnedBlock(LocationDataParser.fromBukkitLocation(block.getLocation()));
        this.playerOwnedBlocks.add(block);
    }

    public void removePlayerOwnedBlock(@NotNull Block block) {
        if (!this.playerOwnedBlocks.contains(block)) return;

        this.getPlanetData().removePlayerOwnedBlock(LocationDataParser.fromBukkitLocation(block.getLocation()));
        this.playerOwnedBlocks.remove(block);
    }

    /**
     * Returns an unmodifiable view of player-owned blocks.
     * Using Collections.unmodifiableSet avoids allocating new Set copies on every call during block break checks.
     */
    @Unmodifiable
    public @NotNull Set<@NotNull Block> getPlayerOwnedBlocks() {
        return Collections.unmodifiableSet(this.playerOwnedBlocks);
    }

    public void setRegionBox() {
        this.regionBox = this.getPlanetData().getPlanetBoundary();
    }

    /**
     * Checks if the given vector is within the planet's region box.
     *
     * @param vector    The vector to check.
     * @param inclusive Whether the check is inclusive (i.e., includes the boundaries).
     * @return True if the vector is within the region box, false otherwise.
     */
    public boolean contains(@NotNull Vector vector, boolean inclusive) {
        final double x = vector.getX();
        final double y = vector.getY();
        final double z = vector.getZ();

        if (inclusive) {
            // Fully inclusive on both ends: [min, max]
            return x >= this.regionBox.getMinX() && x <= this.regionBox.getMaxX()
                    && y >= this.regionBox.getMinY() && y <= this.regionBox.getMaxY()
                    && z >= this.regionBox.getMinZ() && z <= this.regionBox.getMaxZ();
        } else {
            // Fully exclusive on both ends: (min, max)
            return x > this.regionBox.getMinX() && x < this.regionBox.getMaxX()
                    && y > this.regionBox.getMinY() && y < this.regionBox.getMaxY()
                    && z > this.regionBox.getMinZ() && z < this.regionBox.getMaxZ();
        }
    }

    /**
     * Checks if the given block is within the planet's region box.
     * Also checks if it's in the correct world, since the region box is only valid for the planet's world.
     *
     * @param block The block to check.
     * @return True if the block is within the region box, false otherwise.
     */
    public boolean contains(@NotNull Block block) {
        return block.getWorld().equals(this.worldInstance.getBukkitWorld())
                && this.regionBox.contains(block.getLocation().toVector());
    }

    public void onLoad() {
        final PlanetData planetData = this.getPlanetData();

        planetData.getPetEggs().forEach(this::spawnPetEgg);
        planetData.getOreGenerators().forEach(this::activateGenerator);
        planetData.getSpawners().forEach(this::activateSpawner);
        planetData.getCrops().forEach(this::activateCrop);

        this.playerOwnedBlocks.addAll(
                planetData.getPlayerOwnedBlocks().stream()
                        .map(locationData -> LocationDataParser.toBukkitLocation(locationData).getBlock())
                        .collect(Collectors.toSet())
        );

        this.playerOwnedBlockTracker.register();
        this.planetBoundingBoxBlockLimiter.register();

        this.resetCropTickTimer();
    }

    /**
     * Shuts down the planet instance, saving all active entities and executing any registered shutdown fallback actions.
     * Also teleports players to the server spawn if the server is not shutting down.
     * Lastly it posts a {@link RemotePlanetShutdownEvent} to the remote event bus to notify other servers of the planet's shutdown.
     * Use {@link PlanetManager#shutdownPlanet(PlanetInstance)} to safely remove the planet from the manager and trigger this shutdown.
     * @throws IllegalStateException if called from a non-main server thread.
     */
    void shutdownSync() {
        if (!Bukkit.isPrimaryThread()) 
            throw new IllegalStateException("shutdownSync() must be called from the main server thread");
        
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_INSTANCE,
                "Shutting down planet instance: " + this.planetId
        );
        this.getActiveOreGenerators().forEach(PlanetOreGeneratorInstance::save);
        this.getActiveSpawners().forEach(PlanetSpawnerInstance::save);
        this.getActiveCrops().forEach(PlanetCropInstance::save);
        this.getShutdownFallbackActions().forEach(Runnable::run);
        this.getShutdownFallbackActions().clear();

        this.playerOwnedBlockTracker.unregister();
        this.planetBoundingBoxBlockLimiter.unregister();

        // Notify other servers regardless of whether only the planet or the whole server is shutting down.
        INSTANCE.getRemoteEventBus().post(new RemotePlanetShutdownEvent(RemotePlanetData.of(this)));

        // Can't schedule anything while server is shutting down, so only do this if the server isn't shutting down.
        if (!Bukkit.isStopping()) {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLANET_INSTANCE,
                    "Server is not shutting down, scheduling planet shutdown tasks for planet: " + this.planetId
            );
            planetScheduler.schedule(
                    "tp_members_to_spawn",
                    Tasks.sync(INSTANCE, ctx -> {
                        worldInstance.getBukkitWorld().getPlayers().forEach(player ->
                                TELEPORT_MANAGER.teleportToServerSpawn(player, ProtocolServerType.LOBBY)
                        );
                        planetScheduler.cancelAllTasks();
                    }),
                    (id, existingCtx) -> {
                        // should never happen twice at the same time
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLANET_INSTANCE,
                                "Attempted to schedule planet shutdown task when one is already running for planet: " + this.planetId
                        );
                    }
            );

            planetScheduler.schedule(
                    "spawned_eggs_kill",
                    Tasks.sync(INSTANCE, ctx ->
                            this.getSpawnedPetEggs().forEach(PetEggInstance::kill)
                    ),
                    (id, existingCtx) -> {
                        // should never happen twice at the same time
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PET_EGG,
                                "Attempted to schedule planet shutdown egg kill task when one is already running for planet: " + this.planetId
                        );
                    });


            return;
        }


        // If we're here, server is shutting down therefore we can't schedule anything, so just cancel everything
        // and kill all spawned pet eggs
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_INSTANCE,
                "Server is shutting down, cancelling all planet tasks and killing spawned pet eggs for planet: " + this.planetId
        );
        this.planetScheduler.cancelAllTasks();
        this.getSpawnedPetEggs().forEach(PetEggInstance::kill);
    }

    private void resetCropTickTimer() {
        this.remainingCropTicks = Math.min(
                this.getPlanetData().getCropsGrowthTickSpeed(),
                this.remainingCropTicks
        );
    }

    /**
     * Ticks the internal crop timer.
     *
     * @return Whether we should attempt a crop growth
     */
    public boolean tickCrops() {
        this.remainingCropTicks--;
        if (this.remainingCropTicks == 0) {
            this.resetCropTickTimer();
            return true;
        }

        return false;
    }

    /**
     * Get the maximum amount of mobs allowed in a single stack.
     *
     * @param entityType Entity type
     * @return Max mob stack
     */
    public long getMaxMobStack(@NotNull EntityType entityType) {
        return this.activeSpawners.stream()
                .filter(spawner -> spawner.getPlanetSpawnerType().entityType() == entityType)
                // if stacked mobs become available outside the planets we'll need to
                // move the max stack to some mob config
                .mapToLong(spawner -> spawner.getPlanetSpawnerType().maxStack())
                .sum();
    }

    public @NotNull PlanetData getPlanetData() {
        return INSTANCE.getPlanetDataManager().getOrThrow(planetId);
    }
    
    /**
     * Joins the player to the planet, teleporting them to their saved location
     * or the planet's home if no saved location exists.
     *
     * @param player      the player to join the planet
     * @param teleportLoc the location to teleport the player to, can be null
     */
    public void joinPlayer(@NotNull Player player, @Nullable Location teleportLoc) {
        final var planetData = this.getPlanetData();
        final Location tpLoc = teleportLoc != null
                ? teleportLoc
                : LocationDataParser.toBukkitLocation(planetData.getPlanetHomeLocation());
        player.teleportAsync(tpLoc).thenAccept(result -> {
            if (!result) return;

            SOUNDS.get("planet-home").play(player);
            planetData.setLastMemberActivityTimestamp(System.currentTimeMillis());

            this.setImmuneTemporarily(player);
        });
    }

    /**
     * Warps the player to the planet's home location.
     *
     * @param player the player to warp
     */
    public void warpPlayer(@NotNull Player player) {
        final LocationData planetHome = this.getPlanetData().getPlanetHomeLocation();
        final Location homeLoc = LocationDataParser.toBukkitLocation(planetHome);

        final boolean wasAlreadyHere = player.getWorld().equals(homeLoc.getWorld());

        player.teleportAsync(homeLoc).thenAccept(result -> {
            if (!result) return;

            player.sendMessage(ColorUtils.color(
                    PRMessages.PLANET_WARP_USE.get(),
                    Placeholder.parsed("planet_owner", INSTANCE.getPlayerManager().getPlayerNameByIdSafe(this.planetId))
            ));
            SOUNDS.get("planet-warp-use").play(player);

            if (!wasAlreadyHere) {
                final UUID playerId = player.getUniqueId();
                final String senderName = INSTANCE.getPlayerManager().getPlayerNameByIdSafe(playerId);
                PlanetUtils.notifyAllOnlineMembers(
                        this.getPlanetData().getMembersUUIDs(true),
                        playerId,
                        ColorUtils.color(
                                PRMessages.PLANET_WARP_USE_NOTIFY_MEMBERS.get(),
                                Placeholder.parsed("player", senderName)
                        ),
                        SOUNDS.get("planet-warp-use-notify-members")
                );
            }

            this.setImmuneTemporarily(player);
        });
    }

    private void setImmuneTemporarily(@NotNull Player player) {
        player.setInvulnerable(true);

        // there's also a precaution in PlayerPrecautionsListener that removes any invulnerability on player join
        INSTANCE.getTaskScheduler().schedule(Tasks.later(INSTANCE, 60, ctx ->
                player.setInvulnerable(false)
        ));
    }

    public void addOnlineMember(@NotNull UUID memberId) {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_INSTANCE,
                "Adding online member " + memberId + " to planet " + this.planetId
        );
        this.onlineMembers.add(memberId);
    }

    public void removeOnlineMember(@NotNull UUID memberId) {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_INSTANCE,
                "Removing online member " + memberId + " from planet " + this.planetId
        );
        this.onlineMembers.remove(memberId);
    }

    /**
     * Returns an unmodifiable view of online members.
     * Using Collections.unmodifiableSet avoids allocating new Set copies on every call.
     */
    @Unmodifiable
    public @NotNull Set<@NotNull UUID> getOnlineMembers() {
        return Collections.unmodifiableSet(this.onlineMembers);
    }

    @Unmodifiable
    public @NotNull Set<@NotNull Player> getOnlineMembers(boolean includeOwner) {
        return this.getPlanetData().getOnlineMembers(includeOwner);
    }

    /**
     * Gets a set of online members in all servers.
     *
     * @param includeOwner whether to include the owner
     * @return Set of online members
     */
    @Unmodifiable
    public @NotNull Set<@NotNull UUID> getRemoteOnlineMembers(boolean includeOwner) {
        return this.getPlanetData().getRemoteOnlineMembers(includeOwner);
    }

    /**
     * Asynchronously upgrades the island size to the next level by pasting
     * the corresponding upgrade schematic at the world's spawn location.
     *
     * <p>The schematic is pasted ignoring air blocks while preserving biomes
     * and entities. On success, the planet's upgrade level and region box
     * are updated accordingly.
     *
     * @param initiatorId the UUID of the player initiating the upgrade,
     *                    used for error logging
     * @return a CompletableFuture completing with {@code true} if successful,
     * {@code false} if max level reached or schematic paste failed
     * @implNote Callers should verify the player has not reached the maximum upgrade
     * level before invoking this method.
     */
    public @NotNull CompletableFuture<@NotNull Boolean> upgradeIslandSizeAsync(@NotNull UUID initiatorId) {
        final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
        final PlanetData planetData = this.getPlanetData();
        final PlanetConfig config = planetData.getPlanetConfig();
        final PlanetLevelUpgradeConfig upgradeConfig = config.upgrades().levelUpgrades();
        final int nextUpgrade = planetData.getUpgradeLevel(PlanetUpgrade.LEVEL) + 1;

        if (nextUpgrade > upgradeConfig.getMaxUpgrade()) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_UPGRADES,
                    initiatorId,
                    "Player tried to upgrade island size but reached the maximum upgrade level. " +
                            "It should be checked before calling this method."
            );
            return CompletableFuture.completedFuture(false);
        }

        final PlanetLevelUpgrade upgrade = upgradeConfig.get(nextUpgrade);

        final CompletableFuture<Boolean> future = new CompletableFuture<>();
        taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final Clipboard clipboard = upgrade.schematic();
            final World bukkitWorld = worldInstance.getBukkitWorld();
            final Location spawnLoc = bukkitWorld.getSpawnLocation().clone();
            final com.sk89q.worldedit.world.World adaptedWorld = BukkitAdapter.adapt(worldInstance.getBukkitWorld());

            // paste he schematic at the spawn location of the world
            try (EditSession editSession = WorldEdit.getInstance().newEditSession(adaptedWorld)) {
                final Operation operation = new ClipboardHolder(clipboard)
                        .createPaste(editSession)
                        .to(BlockVector3.at(spawnLoc.getBlockX(), spawnLoc.getBlockY(), spawnLoc.getBlockZ()))
                        .ignoreAirBlocks(true)
                        .copyBiomes(true)
                        .copyEntities(true)
                        .build();

                try {
                    Operations.complete(operation);
                } catch (WorldEditException e) {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_UPGRADES,
                            "Failed to paste upgrade schematic for planet: " + this.planetId,
                            e
                    );
                    future.complete(false);
                    return;
                }
            }

            final boolean result = planetData.upgrade(PlanetUpgrade.LEVEL);
            this.setRegionBox();

            future.complete(result);
        }));

        return future;
    }

    public boolean isPlanetActive() {
        return !this.onlineMembers.isEmpty() || !this.getPlanetData().getPlayersInWorld().isEmpty();
    }

    /**
     * Kicks the visitor from the planet, teleporting them to the lobby server spawn.
     *
     * @param visitor The visitor to kick.
     * @implNote This method does not notify anyone about the kick; that should be handled separately.
     */
    public void kickVisitor(@NotNull Player visitor) {
        TELEPORT_MANAGER.teleportToServerSpawn(visitor, ProtocolServerType.LOBBY);
    }

    /**
     * Bans the visitor from the planet.
     *
     * @param visitorId The UUID of the visitor to ban.
     * @implNote This method does not notify anyone about the ban; that should be handled separately.
     */
    public void banVisitor(@NotNull UUID visitorId) {
        final PlanetData planetData = this.getPlanetData();
        planetData.banVisitor(visitorId);
        planetData.postRemoteChange();
    }

    /**
     * Unbans the visitor from the planet.
     *
     * @param visitorId The UUID of the visitor to unban.
     * @implNote This method does not notify anyone about the unban; that should be handled separately.
     */
    public void unBanVisitor(@NotNull UUID visitorId) {
        final PlanetData planetData = this.getPlanetData();
        planetData.unBanVisitor(visitorId);
        planetData.postRemoteChange();
    }
}
