package com.planetrealms.skyblock.booster;

import com.planetrealms.protocol.booster.ProtocolBooster;
import com.planetrealms.protocol.event.booster.UpstreamGlobalBoosterAddEvent;
import com.planetrealms.protocol.event.booster.UpstreamGlobalBoosterRemoveEvent;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.booster.item.BoosterItem;
import com.planetrealms.skyblock.booster.remote.ForwardBoosterTarget;
import com.planetrealms.skyblock.booster.remote.event.ForwardBoosterAddEvent;
import com.planetrealms.skyblock.booster.remote.event.ForwardBoosterRemoveEvent;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Collection;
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
    private final Map<UUID, Booster> globalBoosters = new ConcurrentHashMap<>();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    public void replaceSnapshot(List<ProtocolBooster> boosters) {
        final Map<UUID, Booster> snapshot = new ConcurrentHashMap<>();
        for (ProtocolBooster data : boosters) {
            try {
                final Booster booster = Booster.fromProtocol(data);
                snapshot.put(booster.getUuid(), booster);
            } catch (RuntimeException ex) {
                DEBUG_LOGGER.error(DebugSourceImpl.BOOSTER, "Invalid global booster in startup snapshot " + data.uuid(), ex);
            }
        }
        this.globalBoosters.clear();
        this.globalBoosters.putAll(snapshot);
    }

    public void upsertGlobalBooster(ProtocolBooster data) {
        try {
            final Booster booster = Booster.fromProtocol(data);
            this.globalBoosters.put(booster.getUuid(), booster);
        } catch (RuntimeException ex) {
            DEBUG_LOGGER.error(DebugSourceImpl.BOOSTER, "Invalid global booster update " + data.uuid(), ex);
        }
    }

    public void removeGlobalBoosterFromCache(UUID boosterId) {
        this.globalBoosters.remove(boosterId);
    }

    public Set<Booster> getSet() {
        return Set.copyOf(this.globalBoosters.values());
    }

    /** Only PRProxy may write the global boosters collection. */
    public CompletableFuture<Boolean> addGlobalBooster(Booster booster) {
        return INSTANCE.getProxyEventBus().postToUpstreamAndWaitForResponse(
                        new UpstreamGlobalBoosterAddEvent(booster.toProtocol()))
                .thenApply(Boolean.TRUE::equals)
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(DebugSourceImpl.BOOSTER, "Failed to add global booster " + booster.getUuid(), ex);
                    return false;
                });
    }

    public CompletableFuture<Boolean> removeGlobalBooster(UUID boosterId) {
        return INSTANCE.getProxyEventBus().postToUpstreamAndWaitForResponse(
                        new UpstreamGlobalBoosterRemoveEvent(boosterId))
                .thenApply(Boolean.TRUE::equals)
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(DebugSourceImpl.BOOSTER, "Failed to remove global booster " + boosterId, ex);
                    return false;
                });
    }

    /** Wrapper for callers starting with a player ID, including physical boosters. */
    public CompletableFuture<Boolean> addBooster(UUID targetId, BoosterItem item) {
        return CompletableFuture.supplyAsync(() -> this.playerManager.getRemotePlayerData(targetId, true))
                .thenCompose(remotePlayer -> remotePlayer == null
                        ? CompletableFuture.completedFuture(false)
                        : this.addBoosterSync(remotePlayer, item));
    }

    /** The caller supplies already loaded remote data. This method never blocks the primary thread. */
    public CompletableFuture<Boolean> addBoosterSync(RemotePlayerData remotePlayer, BoosterItem item) {
        final long startTime = this.getNextBoosterStartTime(item.getType(), remotePlayer.getBoosters());
        final Booster booster = this.newBooster(item, startTime);
        final UUID targetId = remotePlayer.getPlayerId();
        final String targetServer = this.playerManager.getServerByPlayerId(targetId);

        if (targetServer != null && !targetServer.equals(INSTANCE.getServerId()))
            return this.forward(new ForwardBoosterAddEvent(ForwardBoosterTarget.PLAYER, targetId, booster), targetServer);

        if (targetServer != null) {
            final PRPlayer player = this.playerManager.getFromCache(targetId);
            return CompletableFuture.completedFuture(player != null && this.addPlayerBoosterLocally(player, booster, false));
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

    private boolean addPlayerBoosterLocally(PRPlayer player, Booster booster, boolean persist) {
        if (!player.getBoosters().add(booster))
            return false;

        player.postRemoteChange();
        return !persist || this.playerManager.saveValue(player);
    }

    public CompletableFuture<Boolean> addPlanetBooster(UUID playerId, BoosterItem item) {
        return CompletableFuture.supplyAsync(() -> {
            final UUID planetId = this.playerManager.getPlanetIdForPlayer(playerId);
            return this.remotePlanetManager.getPlanetDataByPlanetId(planetId, true);
        }).thenCompose(data -> data == null
                ? CompletableFuture.completedFuture(false)
                : this.addPlanetBoosterSync(data, item));
    }

    public CompletableFuture<Boolean> addPlanetBoosterSync(RemotePlanetData data, BoosterItem item) {
        final long startTime = this.getNextBoosterStartTime(item.getType(), data.getBoosters());
        final Booster booster = this.newBooster(item, startTime);
        final UUID planetId = data.getPlanetId();
        final String targetServer = this.remotePlanetManager.getServerByPlanetId(planetId);

        if (targetServer != null && !targetServer.equals(INSTANCE.getServerId()))
            return this.forward(new ForwardBoosterAddEvent(ForwardBoosterTarget.PLANET, planetId, booster), targetServer);

        return CompletableFuture.supplyAsync(() -> {
            final PlanetData planetData = this.planetDataManager.get(planetId, false);
            if (planetData == null)
                return false;
            planetData.addBooster(booster);
            this.planetDataManager.saveValue(planetData);
            return true;
        });
    }

    public CompletableFuture<Boolean> removePlayerBooster(UUID targetId, UUID boosterId) {
        final String targetServer = this.playerManager.getServerByPlayerId(targetId);
        if (targetServer != null && !targetServer.equals(INSTANCE.getServerId()))
            return this.forward(new ForwardBoosterRemoveEvent(ForwardBoosterTarget.PLAYER, targetId, boosterId), targetServer);

        if (targetServer != null) {
            final PRPlayer player = this.playerManager.getFromCache(targetId);
            return CompletableFuture.completedFuture(player != null && this.removePlayerBoosterLocally(player, boosterId, false));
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
        if (!player.getBoosters().removeIf(booster -> booster.getUuid().equals(boosterId)))
            return false;

        player.postRemoteChange();
        return !persist || this.playerManager.saveValue(player);
    }

    public CompletableFuture<Boolean> removePlanetBooster(UUID playerId, UUID boosterId) {
        return CompletableFuture.supplyAsync(() -> this.playerManager.getPlanetIdForPlayer(playerId))
                .thenCompose(planetId -> {
                    final String server = this.remotePlanetManager.getServerByPlanetId(planetId);
                    if (server != null && !server.equals(INSTANCE.getServerId()))
                        return this.forward(new ForwardBoosterRemoveEvent(ForwardBoosterTarget.PLANET, planetId, boosterId), server);

                    return CompletableFuture.supplyAsync(() -> {
                        final PlanetData planet = this.planetDataManager.get(planetId, false);
                        if (planet == null || planet.getBoosters().stream()
                                .noneMatch(booster -> booster.getUuid().equals(boosterId)))
                            return false;
                        planet.removeBooster(boosterId);
                        this.planetDataManager.saveValue(planet);
                        return true;
                    });
                });
    }

    private CompletableFuture<Boolean> forward(com.planetrealms.skyblock.remote.event.ForwardEvent<Boolean> event, String targetServer) {
        return INSTANCE.getRemoteEventBus().postToServerAndWaitForResponse(event, targetServer)
                .thenApply(Boolean.TRUE::equals)
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(DebugSourceImpl.BOOSTER,
                            "Unable to forward booster request to " + targetServer, ex);
                    return false;
                });
    }

    private Booster newBooster(BoosterItem item, long startTime) {
        return new Booster(UUID.randomUUID(), item.getType(), item.getMultiplier(), startTime,
                item.isPermanent() ? -1 : startTime + item.getDuration());
    }

    public void getPlanetBoosters(UUID playerId, java.util.function.Consumer<Set<Booster>> callback) {
        CompletableFuture.supplyAsync(() -> {
            final UUID planetId = this.playerManager.getPlanetIdForPlayer(playerId);
            final RemotePlanetData data = this.remotePlanetManager.getPlanetDataByPlanetId(planetId, true);
            if (data == null)
                return Set.<Booster>of();
            final Set<Booster> boosters = new java.util.HashSet<>(data.getBoosters());
            this.removeExpiredBoosters(boosters);
            return boosters;
        }).thenAccept(callback);
    }

    public float getGlobalBooster(BoosterType type) {
        return this.getMultiplier(type, this.globalBoosters.values());
    }

    public long getNextBoosterStartTime(BoosterType type, Collection<Booster> boosters) {
        final long now = System.currentTimeMillis();
        return Math.max(now, boosters.stream()
                .filter(booster -> booster.getType() == type)
                .filter(booster -> !booster.isPermanent())
                .mapToLong(Booster::getExpireTime)
                .max()
                .orElse(now));
    }

    public float getMultiplier(BoosterType type, Collection<Booster> boosters) {
        final long now = System.currentTimeMillis();
        return (float) boosters.stream()
                .filter(booster -> booster.getType() == type)
                .filter(booster -> booster.getStartTime() <= now)
                .filter(booster -> booster.isPermanent() || booster.getExpireTime() > now)
                .mapToDouble(Booster::getMultiplier)
                .sum();
    }

    public float getPlanetBooster(UUID playerId, BoosterType type) {
        final UUID planetId = this.playerManager.getPlanetIdForPlayer(playerId);
        final RemotePlanetData data = this.remotePlanetManager.getPlanetDataByPlanetId(planetId, true);
        if (data == null)
            return 0;
        return this.getMultiplier(type, data.getBoosters());
    }

    public boolean removeExpiredBoosters(Collection<Booster> boosters) {
        final long now = System.currentTimeMillis();
        final Set<Booster> removal = boosters.stream()
                .filter(booster -> !booster.isPermanent() && booster.getExpireTime() <= now)
                .collect(Collectors.toSet());
        return boosters.removeAll(removal);
    }

    /** Proxy owns expiry. This only prunes stale data in the backend read cache. */
    public void removeExpiredGlobalBoosters() {
        final long now = System.currentTimeMillis();
        this.globalBoosters.values().removeIf(booster -> !booster.isPermanent() && booster.getExpireTime() <= now);
    }
}
