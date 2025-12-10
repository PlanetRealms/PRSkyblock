package gg.mylittleplanet.skyblock.booster;

import gg.mylittleplanet.commons.mongo.MongoDataManager;
import gg.mylittleplanet.morphia.Datastore;
import gg.mylittleplanet.skyblock.booster.remote.RemoteBoosterTarget;
import gg.mylittleplanet.skyblock.booster.remote.event.RemoteBoosterAddEvent;
import gg.mylittleplanet.skyblock.booster.remote.event.RemoteBoosterRemoveEvent;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class BoosterManager extends MongoDataManager<Booster> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    public BoosterManager(@NotNull Datastore datastore) {
        super(
                datastore,
                Booster.class
        );
    }

    @Override
    public void scheduleSaving(@NotNull Runnable saveAction) {
        INSTANCE.getTaskScheduler().schedule(Tasks.timerAsync(
                INSTANCE, 20 * 60, 20 * 60, ctx -> saveAction.run())
        );
    }

    /**
     * Adds a booster to a player.
     * @param targetId Player ID to add to
     * @param booster Booster to add
     * @implNote This is safe to call from main thread, player data is obtained asynchronously.
     */
    public void addBooster(@NotNull UUID targetId, @NotNull Booster booster) {
        final String targetServer = this.playerManager.getServerByPlayerId(targetId);
        if (targetServer != null && !targetServer.equals(INSTANCE.getServerId())) {
            INSTANCE.getRemoteEventBus().postToServer(
                    new RemoteBoosterAddEvent(RemoteBoosterTarget.PLAYER, targetId, booster),
                    targetServer
            );
            return;
        }

        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final MLPPlayer player = this.playerManager.get(targetId, false);
            if (player == null) return;

            player.getBoosters().add(booster);
            if (Bukkit.getPlayer(targetId) == null)
                playerManager.saveValue(player);
        }));
    }


    /**
     * Adds a global booster and notifies remote servers.
     * @param booster Booster to add
     */
    public void addGlobalBooster(@NotNull Booster booster) {
        this.add(booster);

        INSTANCE.getRemoteEventBus().post(new RemoteBoosterAddEvent(RemoteBoosterTarget.GLOBAL, null, booster));
    }

    /**
     * Adds a planet booster.
     * @param targetId Target planet ID
     * @param booster Booster to add
     * @implNote This entire method is run asynchronously.
     */
    public void addPlanetBooster(@NotNull UUID targetId, @NotNull Booster booster) {
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = this.playerManager.getPlanetIdForPlayer(targetId);

            final String targetServer = this.remotePlanetManager.getServerByPlanetId(planetId);
            if (targetServer != null) {
                INSTANCE.getRemoteEventBus().postToServer(
                        new RemoteBoosterAddEvent(RemoteBoosterTarget.PLANET, planetId, booster),
                        targetServer
                );
                return;
            }

            final PlanetData planetData = this.planetDataManager.get(planetId, false);
            if (planetData == null) return;

            planetData.addBooster(booster);
            this.planetDataManager.saveValue(planetData);
        }));
    }

    /**
     * Remove a planet booster.
     * @param targetId Target planet ID
     * @param boosterId Booster to remove
     * @implNote This entire method is run asynchronously.
     */
    public void removePlanetBooster(@NotNull UUID targetId, @NotNull UUID boosterId) {
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = this.playerManager.getPlanetIdForPlayer(targetId);

            final String targetServer = this.remotePlanetManager.getServerByPlanetId(planetId);
            if (targetServer != null) {
                INSTANCE.getRemoteEventBus().postToServer(
                        new RemoteBoosterRemoveEvent(RemoteBoosterTarget.PLANET, planetId, boosterId),
                        targetServer
                );
                return;
            }

            final PlanetData planetData = this.planetDataManager.get(planetId, false);
            if (planetData == null) return;

            planetData.removeBooster(boosterId);
            this.planetDataManager.saveValue(planetData);
        }));
    }

    /**
     * Remove a player booster.
     * @param targetId Target planet ID
     * @param boosterId Booster to remove
     * @implNote This entire method is run asynchronously.
     */
    public void removePlayerBooster(@NotNull UUID targetId, @NotNull UUID boosterId) {
        final String targetServer = this.playerManager.getServerByPlayerId(targetId);
        if (targetServer != null && !targetServer.equals(INSTANCE.getServerId())) {
            INSTANCE.getRemoteEventBus().postToServer(
                    new RemoteBoosterRemoveEvent(RemoteBoosterTarget.PLAYER, targetId, boosterId),
                    targetServer
            );
            return;
        }

        INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, ctx -> {
            final MLPPlayer player = this.playerManager.get(targetId, false);
            if (player == null) return;

            player.getBoosters().removeIf(booster -> booster.getUuid().equals(boosterId));
            if (Bukkit.getPlayer(targetId) == null)
                playerManager.saveValue(player);
        }));
    }

    /**
     * Gets the planet boosters.
     * @param targetId Target planet ID
     * @param callback Callback for the set of boosters
     * @implNote This entire method is run asynchronously.
     */
    public void getPlanetBoosters(@NotNull UUID targetId, @NotNull Consumer<@NotNull Set<@NotNull Booster>> callback) {
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = this.playerManager.getPlanetIdForPlayer(targetId);

            final RemotePlanetData remotePlanetData = this.remotePlanetManager.getPlanetDataByPlanetId(planetId, true);
            final Set<Booster> boosters = remotePlanetData.getBoosters();
            this.removeExpiredBoosters(boosters);
            callback.accept(boosters);
        }));
    }

    /**
     * Get the current global booster.
     * @param type Type of booster
     * @return booster multiplier
     */
    public float getGlobalBooster(@NotNull BoosterType type) {
        this.removeExpiredGlobalBoosters();
        return this.getMultiplier(type, this.getSet());
    }

    /**
     * Gets the multiplier for a custom collection of boosters.
     * @param boosterType Booster type
     * @param boosters Collection of boosters
     * @return booster multiplier
     */
    public float getMultiplier(@NotNull BoosterType boosterType, @NotNull Collection<@NotNull Booster> boosters) {
        return (float) boosters.stream()
                .filter(booster -> booster.getType() == boosterType)
                .mapToDouble(Booster::getMultiplier)
                .sum();
    }

    /**
     * Gets the multiplier for a planet.
     * @param playerId Player ID, must have a planet
     * @param boosterType Booster type
     * @return Planet multiplier
     */
    public float getPlanetBooster(@NotNull UUID playerId, @NotNull BoosterType boosterType) {
        final UUID planetId = this.playerManager.getPlanetIdForPlayer(playerId);
        final RemotePlanetData remotePlanetData = this.remotePlanetManager.getPlanetDataByPlanetId(planetId, true);
        final Set<Booster> boosters = remotePlanetData.getBoosters();
        this.removeExpiredBoosters(boosters);
        return this.getMultiplier(boosterType, boosters);
    }

    /**
     * Remove expired boosters from a collection.
     * This is usually an internal method.
     * @param boosters Booster collection
     * @return True if the collection changed
     */
    public boolean removeExpiredBoosters(@NotNull Collection<@NotNull Booster> boosters) {
        final long currentTime = System.currentTimeMillis();
        final Set<Booster> removal = boosters.stream()
                .filter(booster -> booster.getExpireTime() < currentTime && !booster.isPermanent())
                .collect(Collectors.toSet());
        return boosters.removeAll(removal);
    }

    /**
     * Remove expired global boosters, and saves them if they change.
     */
    public void removeExpiredGlobalBoosters() {
        if (this.removeExpiredBoosters(this.getSet()))
            this.saveAction();
    }

    @Override
    public boolean remove(@NotNull Booster data) {
        final boolean result = super.remove(data);
        if (result)
            this.saveAction();
        return result;
    }

    /**
     * Remove a booster from cache.
     * @param uniqueId Booster ID
     */
    public void removeFromCache(@NotNull UUID uniqueId) {
        this.getSet().stream()
                .filter(booster -> booster.getUuid().equals(uniqueId))
                .forEach(super::remove);
    }

    @Override
    public void set(@NotNull Collection<Booster> data) {
        super.set(data);
        this.saveAction();
    }

    @Override
    public boolean add(@NotNull Booster data) {
        final boolean result = super.add(data);
        if (result)
            this.saveAction();
        return result;
    }

    @Override
    public @NotNull Collection<Booster> addAll(@NotNull Collection<Booster> data) {
        final Collection<Booster> col = super.addAll(data);
        this.saveAction();
        return col;
    }

    @Override
    public void clear() {
        super.clear();
        this.saveAction();
    }
}
