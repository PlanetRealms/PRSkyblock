package com.planetrealms.skyblock.booster;

import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.protocol.booster.BoosterType;
import com.planetrealms.protocol.booster.ProtocolBooster;
import com.planetrealms.protocol.communication.ForwardRequest;
import com.planetrealms.protocol.communication.booster.GlobalBoosterAddRequest;
import com.planetrealms.protocol.communication.booster.GlobalBoosterRemoveRequest;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.booster.item.BoosterItem;
import com.planetrealms.skyblock.booster.remote.BoosterTarget;
import com.planetrealms.skyblock.booster.remote.communication.BoosterAddRequest;
import com.planetrealms.skyblock.booster.remote.communication.BoosterRemoveRequest;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Global boosters are a proxy-owned read cache. Player and planet boosters are
 * persisted with their respective player/planet data on the authoritative backend.
 */
@NotNullByDefault
public class BoosterManager {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final BackendRequestExecutor requestExecutor = INSTANCE.getBackendRequestExecutor();
    private final String serverId = INSTANCE.getServerId();
    private final Map<UUID, ProtocolBooster> globalBoosters = new ConcurrentHashMap<>();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    public void replaceSnapshot(List<ProtocolBooster> boosters) {
        final Map<UUID, ProtocolBooster> snapshot = new ConcurrentHashMap<>();
        for (ProtocolBooster booster : boosters)
            snapshot.put(booster.getUuid(), booster);
        this.globalBoosters.clear();
        this.globalBoosters.putAll(snapshot);
    }

    public void upsertGlobalBooster(ProtocolBooster data) {
        this.globalBoosters.put(data.getUuid(), data);
    }

    public void removeGlobalBoosterFromCache(UUID boosterId) {
        this.globalBoosters.remove(boosterId);
    }

    @Unmodifiable
    public Set<ProtocolBooster> getSet() {
        return Set.copyOf(this.globalBoosters.values());
    }

    /**
     * Only PRProxy may write the global boosters collection.
     */
    public CompletableFuture<Boolean> addGlobalBooster(ProtocolBooster booster) {
        return requestExecutor.requestProxy(new GlobalBoosterAddRequest(booster))
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(DebugSourceImpl.BOOSTER, "Failed to add global booster " + booster.getUuid(), ex);
                    return false;
                });
    }

    /**
     * Redeem a physical GLOBAL booster through the proxy-owned global booster store.
     */
    public CompletableFuture<Boolean> addGlobalBooster(BoosterItem item) {
        return this.addGlobalBooster(this.newBooster(item, System.currentTimeMillis()));
    }

    public CompletableFuture<Boolean> removeGlobalBooster(UUID boosterId) {
        return requestExecutor.requestProxy(new GlobalBoosterRemoveRequest(boosterId))
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(DebugSourceImpl.BOOSTER, "Failed to remove global booster " + boosterId, ex);
                    return false;
                });
    }

    /**
     * Wrapper for callers starting with a player ID, including physical boosters.
     */
    public CompletableFuture<Boolean> addBooster(UUID targetId, BoosterItem item) {
        return CompletableFuture.supplyAsync(() -> this.playerManager.getRemotePlayerData(targetId, true))
                .thenCompose(remotePlayer -> remotePlayer == null
                        ? CompletableFuture.completedFuture(false)
                        : this.addBooster(remotePlayer, item)
                );
    }

    /**
     * Adds a booster using already loaded remote player data.
     */
    public CompletableFuture<Boolean> addBooster(RemotePlayerData remotePlayer, BoosterItem item) {
        final long startTime = this.getNextBoosterStartTime(item.getType(), remotePlayer.getBoosters());
        final ProtocolBooster booster = this.newBooster(item, startTime);
        final UUID targetId = remotePlayer.getPlayerId();
        final String targetServer = this.playerManager.getServerByPlayerId(targetId);

        if (targetServer != null && !targetServer.equals(serverId))
            return this.forward(new BoosterAddRequest(BoosterTarget.PLAYER, targetId, booster), targetServer);

        if (targetServer != null) {
            return taskScheduler.supplySync(INSTANCE, () -> {
                final PRPlayer player = this.playerManager.getFromCache(targetId);
                return player != null && this.addPlayerBoosterLocally(player, booster, false);
            });
        }

        return CompletableFuture.supplyAsync(() -> {
            // A player connecting while the operation was queued must be handled by its owning server.
            if (this.playerManager.getServerByPlayerId(targetId) != null)
                return false;

            final PRPlayer player = this.playerManager.get(targetId, false);
            if (player == null || this.playerManager.getServerByPlayerId(targetId) != null)
                return false;
            return this.addPlayerBoosterLocally(player, booster, true);
        });
    }

    private boolean addPlayerBoosterLocally(PRPlayer player, ProtocolBooster booster, boolean persist) {
        if (!player.addBooster(booster))
            return false;

        return !persist || this.playerManager.saveValue(player);
    }

    public CompletableFuture<Boolean> addPlanetBooster(UUID playerId, BoosterItem item) {
        return CompletableFuture.supplyAsync(() -> {
                    final UUID planetId = this.playerManager.getPlanetIdForPlayer(playerId);
                    return this.remotePlanetManager.getPlanetDataByPlanetId(planetId, true);
                })
                .thenCompose(data -> data == null
                        ? CompletableFuture.completedFuture(false)
                        : this.addPlanetBooster(data, item)
                );
    }

    public CompletableFuture<Boolean> addPlanetBooster(RemotePlanetData data, BoosterItem item) {
        final long startTime = this.getNextBoosterStartTime(item.getType(), data.getBoosters());
        final ProtocolBooster booster = this.newBooster(item, startTime);
        final UUID planetId = data.getPlanetId();
        final String targetServer = this.remotePlanetManager.getServerByPlanetId(planetId);

        if (targetServer != null && !targetServer.equals(serverId))
            return this.forward(new BoosterAddRequest(BoosterTarget.PLANET, planetId, booster), targetServer);

        return CompletableFuture.supplyAsync(() -> {
            final PlanetData planetData = this.planetDataManager.get(planetId, false);
            if (planetData == null)
                return false;
            planetData.addBooster(booster);
            return this.planetDataManager.saveValue(planetData);
        });
    }

    public CompletableFuture<Boolean> removePlayerBooster(UUID targetId, UUID boosterId) {
        final String targetServer = this.playerManager.getServerByPlayerId(targetId);
        if (targetServer != null && !targetServer.equals(serverId))
            return this.forward(new BoosterRemoveRequest(BoosterTarget.PLAYER, targetId, boosterId), targetServer);

        if (targetServer != null) {
            return taskScheduler.supplySync(INSTANCE, () -> {
                final PRPlayer player = this.playerManager.getFromCache(targetId);
                return player != null && this.removePlayerBoosterLocally(player, boosterId, false);
            });
        }

        return CompletableFuture.supplyAsync(() -> {
            if (this.playerManager.getServerByPlayerId(targetId) != null)
                return false;
            final PRPlayer player = this.playerManager.get(targetId, false);
            if (player == null || this.playerManager.getServerByPlayerId(targetId) != null)
                return false;
            return this.removePlayerBoosterLocally(player, boosterId, true);
        });
    }

    private boolean removePlayerBoosterLocally(PRPlayer player, UUID boosterId, boolean persist) {
        if (!player.removeBooster(boosterId))
            return false;
        
        return !persist || this.playerManager.saveValue(player);
    }

    public CompletableFuture<Boolean> removePlanetBooster(UUID playerId, UUID boosterId) {
        return CompletableFuture.supplyAsync(() -> this.playerManager.getPlanetIdForPlayer(playerId))
                .thenCompose(planetId -> {
                    final String server = this.remotePlanetManager.getServerByPlanetId(planetId);
                    if (server != null && !server.equals(serverId))
                        return this.forward(new BoosterRemoveRequest(BoosterTarget.PLANET, planetId, boosterId), server);

                    return CompletableFuture.supplyAsync(() -> {
                        final PlanetData planet = this.planetDataManager.get(planetId, false);
                        if (planet == null || planet.getBoosters().stream()
                                .noneMatch(booster -> booster.getUuid().equals(boosterId)))
                            return false;
                        planet.removeBooster(boosterId);
                        return this.planetDataManager.saveValue(planet);
                    });
                });
    }

    private CompletableFuture<Boolean> forward(ForwardRequest<Boolean> event, String targetServer) {
        return requestExecutor.forward(targetServer, event)
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(
                        DebugSourceImpl.BOOSTER,
                        "Unable to forward booster request to " + targetServer,
                        ex
                    )
                    ;
                    return false;
                });
    }

    private ProtocolBooster newBooster(BoosterItem item, long startTime) {
        return new ProtocolBooster(
                UUID.randomUUID(), 
                item.getType(), 
                item.getMultiplier(), 
                startTime,
                item.isPermanent() 
                        ? -1 
                        : startTime + item.getDuration()
        );
    }

    public CompletableFuture<@Unmodifiable Set<ProtocolBooster>> getPlanetBoosters(UUID playerId) {
        return CompletableFuture.supplyAsync(() -> {
            final UUID planetId = this.playerManager.getPlanetIdForPlayer(playerId);
            final RemotePlanetData data = this.remotePlanetManager.getPlanetDataByPlanetId(planetId, true);
            if (data == null)
                return Set.of();
            final Set<ProtocolBooster> boosters = new HashSet<>(data.getBoosters());
            this.removeExpiredBoosters(boosters);
            return Set.copyOf(boosters);
        });
    }

    public float getGlobalBooster(BoosterType type) {
        return this.getMultiplier(type, this.globalBoosters.values());
    }

    public long getNextBoosterStartTime(BoosterType type, Collection<ProtocolBooster> boosters) {
        final long now = System.currentTimeMillis();
        return Math.max(
                now,
                boosters.stream()
                        .filter(booster -> booster.getType() == type)
                        .filter(booster -> !booster.isPermanent())
                        .mapToLong(ProtocolBooster::getExpireTime)
                        .max()
                        .orElse(now)
        );
    }

    public float getMultiplier(BoosterType type, Collection<ProtocolBooster> boosters) {
        final long now = System.currentTimeMillis();
        return (float) boosters.stream()
                .filter(booster -> booster.getType() == type)
                .filter(booster -> booster.getStartTime() <= now)
                .filter(booster -> booster.isPermanent() || booster.getExpireTime() > now)
                .mapToDouble(ProtocolBooster::getMultiplier)
                .sum();
    }

    public float getPlanetBooster(UUID playerId, BoosterType type) {
        final UUID planetId = this.playerManager.getPlanetIdForPlayer(playerId);
        final RemotePlanetData data = this.remotePlanetManager.getPlanetDataByPlanetId(planetId, true);
        if (data == null)
            return 0;
        return this.getMultiplier(type, data.getBoosters());
    }

    public boolean removeExpiredBoosters(Collection<ProtocolBooster> boosters) {
        final long now = System.currentTimeMillis();
        final Set<ProtocolBooster> removal = boosters.stream()
                .filter(booster -> !booster.isPermanent() && booster.getExpireTime() <= now)
                .collect(Collectors.toSet());
        return boosters.removeAll(removal);
    }

    /**
     * Proxy owns expiry. This only prunes stale data in the backend read cache.
     */
    public void removeExpiredGlobalBoosters() {
        final long now = System.currentTimeMillis();
        this.globalBoosters.values().removeIf(booster -> !booster.isPermanent() && booster.getExpireTime() <= now);
    }
}
