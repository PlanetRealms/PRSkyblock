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
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class BoosterManager extends MongoDataManager<Booster> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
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

    public void addBooster(@NotNull UUID targetId, @NotNull BoosterItem item) {
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final RemotePlayerData remotePlayer = this.playerManager.getRemotePlayerData(targetId, true);
            if (remotePlayer == null) return;

            final long startTime = this.getNextBoosterStartTime(item.getType(), remotePlayer.getBoosters());

            final Booster booster = new Booster(
                    UUID.randomUUID(),
                    item.getType(),
                    item.getMultiplier(),
                    startTime,
                    startTime + item.getDuration()
            );

            final String targetServer = this.playerManager.getServerByPlayerId(targetId);
            if (targetServer != null) {
                INSTANCE.getRemoteEventBus().postToServer(
                        new ForwardBoosterAddEvent(ForwardBoosterTarget.PLAYER, targetId, booster),
                        targetServer
                );
                return;
            }

            final PRPlayer player = this.playerManager.get(targetId, false);
            if (player == null) return;

            player.getBoosters().add(booster);
            if (Bukkit.getPlayer(targetId) == null)
                playerManager.saveValue(player);
        }));
    }

    public void addGlobalBooster(@NotNull Booster booster) {
        this.add(booster);

        INSTANCE.getRemoteEventBus().post(new RemoteGlobalBoosterAddEvent(booster));
    }

    /**
     * Adds a booster received from the global booster notification to the local cache.
     * The originating server has already requested the database save.
     */
    public void cacheGlobalBoosterFromRemote(@NotNull Booster booster) {
        super.add(booster);
    }

    public boolean removeGlobalBooster(@NotNull UUID boosterId) {
        final boolean removed = this.getSet().removeIf(booster -> booster.getUuid().equals(boosterId));
        if (!removed)
            return false;

        this.saveAction();
        INSTANCE.getRemoteEventBus().post(new RemoteGlobalBoosterRemoveEvent(boosterId));
        return true;
    }

    public void addPlanetBooster(@NotNull UUID targetId, @NotNull BoosterItem item) {
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = this.playerManager.getPlanetIdForPlayer(targetId);
            final RemotePlanetData remotePlanetData = this.remotePlanetManager.getPlanetDataByPlanetId(planetId, true);
            if (remotePlanetData == null) return;

            final long startTime = this.getNextBoosterStartTime(item.getType(), remotePlanetData.getBoosters());

            final Booster booster = new Booster(
                    UUID.randomUUID(),
                    item.getType(),
                    item.getMultiplier(),
                    startTime,
                    startTime + item.getDuration()
            );

            final String targetServer = this.remotePlanetManager.getServerByPlanetId(planetId);
            if (targetServer != null) {
                INSTANCE.getRemoteEventBus().postToServer(
                        new ForwardBoosterAddEvent(ForwardBoosterTarget.PLANET, planetId, booster),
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

    public void removePlanetBooster(@NotNull UUID targetId, @NotNull UUID boosterId) {
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = this.playerManager.getPlanetIdForPlayer(targetId);

            final String targetServer = this.remotePlanetManager.getServerByPlanetId(planetId);
            if (targetServer != null) {
                INSTANCE.getRemoteEventBus().postToServer(
                        new ForwardBoosterRemoveEvent(ForwardBoosterTarget.PLANET, planetId, boosterId),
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

    public void removePlayerBooster(@NotNull UUID targetId, @NotNull UUID boosterId) {
        final String targetServer = this.playerManager.getServerByPlayerId(targetId);
        if (targetServer != null && !targetServer.equals(INSTANCE.getServerId())) {
            INSTANCE.getRemoteEventBus().postToServer(
                    new ForwardBoosterRemoveEvent(ForwardBoosterTarget.PLAYER, targetId, boosterId),
                    targetServer
            );
            return;
        }

        INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, ctx -> {
            final PRPlayer player = this.playerManager.get(targetId, false);
            if (player == null) return;

            player.getBoosters().removeIf(booster -> booster.getUuid().equals(boosterId));
            if (Bukkit.getPlayer(targetId) == null)
                playerManager.saveValue(player);
        }));
    }

    public void getPlanetBoosters(@NotNull UUID targetId, @NotNull Consumer<@NotNull Set<@NotNull Booster>> callback) {
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = this.playerManager.getPlanetIdForPlayer(targetId);

            final RemotePlanetData remotePlanetData = this.remotePlanetManager.getPlanetDataByPlanetId(planetId, true);
            final Set<Booster> boosters = remotePlanetData.getBoosters();
            this.removeExpiredBoosters(boosters);
            callback.accept(boosters);
        }));
    }

    public float getGlobalBooster(@NotNull BoosterType type) {
        this.removeExpiredGlobalBoosters();
        return this.getMultiplier(type, this.getSet());
    }

    public long getNextBoosterStartTime(@NotNull BoosterType boosterType, @NotNull Collection<@NotNull Booster> boosters) {
        return boosters.stream()
                .filter(booster -> booster.getType() == boosterType)
                .mapToLong(Booster::getExpireTime)
                .max()
                .orElse(System.currentTimeMillis());
    }

    public float getMultiplier(@NotNull BoosterType boosterType, @NotNull Collection<@NotNull Booster> boosters) {
        return (float) boosters.stream()
                .filter(booster -> booster.getType() == boosterType)
                .filter(booster -> booster.getStartTime() < System.currentTimeMillis())
                .mapToDouble(Booster::getMultiplier)
                .sum();
    }

    public float getPlanetBooster(@NotNull UUID playerId, @NotNull BoosterType boosterType) {
        final UUID planetId = this.playerManager.getPlanetIdForPlayer(playerId);
        final RemotePlanetData remotePlanetData = this.remotePlanetManager.getPlanetDataByPlanetId(planetId, true);
        final Set<Booster> boosters = remotePlanetData.getBoosters();
        this.removeExpiredBoosters(boosters);
        return this.getMultiplier(boosterType, boosters);
    }

    public boolean removeExpiredBoosters(@NotNull Collection<@NotNull Booster> boosters) {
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
    public boolean remove(@NotNull Booster data) {
        final boolean result = super.remove(data);
        if (result)
            this.saveAction();
        return result;
    }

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
