package com.planetrealms.skyblock.booster;

import com.planetrealms.commons.mongo.MongoDataManager;
import com.planetrealms.morphia.Datastore;
import com.planetrealms.skyblock.booster.item.BoosterItem;
import com.planetrealms.skyblock.booster.remote.ForwardBoosterTarget;
import com.planetrealms.skyblock.booster.remote.event.ForwardBoosterAddEvent;
import com.planetrealms.skyblock.booster.remote.event.ForwardBoosterRemoveEvent;
import com.planetrealms.skyblock.booster.remote.event.RemoteGlobalBoosterAddEvent;
import com.planetrealms.skyblock.booster.remote.event.RemoteGlobalBoosterRemoveEvent;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
public class BoosterManager extends MongoDataManager<Booster> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    public BoosterManager(Datastore datastore) {
        super(datastore, Booster.class);
    }

    @Override
    public void scheduleSaving(Runnable saveAction) {
        INSTANCE.getTaskScheduler().schedule(Tasks.timerAsync(
                INSTANCE, 20 * 60, 20 * 60, _ -> saveAction.run())
        );
    }

    public CompletableFuture<Boolean> addBoosterSync(RemotePlayerData remotePlayer, BoosterItem item) {
        if (Bukkit.isPrimaryThread())
            throw new IllegalStateException("addBoosterSync cannot be called from the main thread.");

        final long startTime = this.getNextBoosterStartTime(item.getType(), remotePlayer.getBoosters());

        final Booster booster = new Booster(
                UUID.randomUUID(),
                item.getType(),
                item.getMultiplier(),
                startTime,
                startTime + item.getDuration()
        );

        final UUID targetId = remotePlayer.getPlayerId();
        final String targetServer = this.playerManager.getServerByPlayerId(targetId);
        if (targetServer != null) {
            return INSTANCE.getRemoteEventBus().postToServerAndWaitForResponse(
                    new ForwardBoosterAddEvent(ForwardBoosterTarget.PLAYER, targetId, booster),
                    targetServer
            );
        }

        final PRPlayer player = this.playerManager.get(targetId, false);
        if (player == null)
            return CompletableFuture.completedFuture(false);

        player.getBoosters().add(booster);
        if (Bukkit.getPlayer(targetId) == null)
            playerManager.saveValue(player);

        return CompletableFuture.completedFuture(true);
    }

    public void addGlobalBooster(Booster booster) {
        this.add(booster);

        INSTANCE.getRemoteEventBus().post(new RemoteGlobalBoosterAddEvent(booster));
    }

    /**
     * Adds a booster received from the global booster notification to the local cache.
     * The originating server has already requested the database save.
     */
    public void cacheGlobalBoosterFromRemote(Booster booster) {
        super.add(booster);
    }

    public boolean removeGlobalBooster(UUID boosterId) {
        final boolean removed = this.getSet().removeIf(booster -> booster.getUuid().equals(boosterId));
        if (!removed)
            return false;

        this.saveAction();
        INSTANCE.getRemoteEventBus().post(new RemoteGlobalBoosterRemoveEvent(boosterId));
        return true;
    }

    public CompletableFuture<Boolean> addPlanetBoosterSync(RemotePlanetData remotePlanetData, BoosterItem item) {
        final long startTime = this.getNextBoosterStartTime(item.getType(), remotePlanetData.getBoosters());

        final Booster booster = new Booster(
                UUID.randomUUID(),
                item.getType(),
                item.getMultiplier(),
                startTime,
                startTime + item.getDuration()
        );

        final UUID planetId = remotePlanetData.getPlanetId();
        final String targetServer = this.remotePlanetManager.getServerByPlanetId(planetId);
        if (targetServer != null) {
            return INSTANCE.getRemoteEventBus().postToServerAndWaitForResponse(
                    new ForwardBoosterAddEvent(ForwardBoosterTarget.PLANET, planetId, booster),
                    targetServer
            );
        }

        final PlanetData planetData = this.planetDataManager.get(planetId, false);
        if (planetData == null)
            return CompletableFuture.completedFuture(false);

        planetData.addBooster(booster);
        this.planetDataManager.saveValue(planetData);
        return CompletableFuture.completedFuture(true);
    }

    public CompletableFuture<Boolean> removePlanetBooster(UUID targetId, UUID boosterId) {
        this.taskScheduler.schedule(Tasks.async(INSTANCE, _ -> {
            final UUID planetId = this.playerManager.getPlanetIdForPlayer(targetId);

            final String targetServer = this.remotePlanetManager.getServerByPlanetId(planetId);
            if (targetServer != null) {
                return INSTANCE.getRemoteEventBus().postToServerAndWaitForResponse(
                        new ForwardBoosterRemoveEvent(ForwardBoosterTarget.PLANET, planetId, boosterId),
                        targetServer
                );
            }

            final PlanetData planetData = this.planetDataManager.get(planetId, false);
            if (planetData == null)
                return CompletableFuture.completedFuture(false);

            planetData.removeBooster(boosterId);
            this.planetDataManager.saveValue(planetData);
        }));
    }

    public void removePlayerBooster(UUID targetId, UUID boosterId) {
        final String targetServer = this.playerManager.getServerByPlayerId(targetId);
        if (targetServer != null && !targetServer.equals(INSTANCE.getServerId())) {
            INSTANCE.getRemoteEventBus().postToServer(
                    new ForwardBoosterRemoveEvent(ForwardBoosterTarget.PLAYER, targetId, boosterId),
                    targetServer
            );
            return;
        }

        INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, _ -> {
            final PRPlayer player = this.playerManager.get(targetId, false);
            if (player == null) return;

            player.getBoosters().removeIf(booster -> booster.getUuid().equals(boosterId));
            if (Bukkit.getPlayer(targetId) == null)
                playerManager.saveValue(player);
        }));
    }

    public void getPlanetBoosters(UUID targetId, Consumer<Set<Booster>> callback) {
        this.taskScheduler.schedule(Tasks.async(INSTANCE, _ -> {
            final UUID planetId = this.playerManager.getPlanetIdForPlayer(targetId);

            final RemotePlanetData remotePlanetData = this.remotePlanetManager.getPlanetDataByPlanetId(planetId, true);
            final Set<Booster> boosters = remotePlanetData.getBoosters();
            this.removeExpiredBoosters(boosters);
            callback.accept(boosters);
        }));
    }

    public float getGlobalBooster(BoosterType type) {
        this.removeExpiredGlobalBoosters();
        return this.getMultiplier(type, this.getSet());
    }

    public long getNextBoosterStartTime(BoosterType boosterType, Collection<Booster> boosters) {
        return boosters.stream()
                .filter(booster -> booster.getType() == boosterType)
                .mapToLong(Booster::getExpireTime)
                .max()
                .orElse(System.currentTimeMillis());
    }

    public float getMultiplier(BoosterType boosterType, Collection<Booster> boosters) {
        return (float) boosters.stream()
                .filter(booster -> booster.getType() == boosterType)
                .filter(booster -> booster.getStartTime() < System.currentTimeMillis())
                .mapToDouble(Booster::getMultiplier)
                .sum();
    }

    public float getPlanetBooster(UUID playerId, BoosterType boosterType) {
        final UUID planetId = this.playerManager.getPlanetIdForPlayer(playerId);
        final RemotePlanetData remotePlanetData = this.remotePlanetManager.getPlanetDataByPlanetId(planetId, true);
        final Set<Booster> boosters = remotePlanetData.getBoosters();
        this.removeExpiredBoosters(boosters);
        return this.getMultiplier(boosterType, boosters);
    }

    public boolean removeExpiredBoosters(Collection<Booster> boosters) {
        final long currentTime = System.currentTimeMillis();
        final Set<Booster> removal = boosters.stream()
                .filter(booster -> booster.getExpireTime() < currentTime && !booster.isPermanent())
                .collect(Collectors.toSet());
        return boosters.removeAll(removal);
    }

    public void removeExpiredGlobalBoosters() {
        if (this.removeExpiredBoosters(this.getSet()))
            this.saveAction();
    }

    @Override
    public boolean remove(Booster data) {
        final boolean result = super.remove(data);
        if (result)
            this.saveAction();
        return result;
    }

    public void removeFromCache(UUID uniqueId) {
        this.getSet().stream()
                .filter(booster -> booster.getUuid().equals(uniqueId))
                .forEach(super::remove);
    }

    @Override
    public void set(Collection<Booster> data) {
        super.set(data);
        this.saveAction();
    }

    @Override
    public boolean add(Booster data) {
        final boolean result = super.add(data);
        if (result)
            this.saveAction();
        return result;
    }

    @Override
    public Collection<Booster> addAll(Collection<Booster> data) {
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
