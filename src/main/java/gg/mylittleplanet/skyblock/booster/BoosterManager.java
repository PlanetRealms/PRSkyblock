package gg.mylittleplanet.skyblock.booster;

import gg.mylittleplanet.morphia.Datastore;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.booster.remote.RemoteBoosterTarget;
import gg.mylittleplanet.skyblock.booster.remote.event.RemoteBoosterAddEvent;
import gg.mylittleplanet.skyblock.booster.remote.event.RemoteBoosterRemoveEvent;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.mongo.MongoDataManager;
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

    public BoosterManager(@NotNull MLPSkyblock plugin, @NotNull Datastore datastore) {
        super(
                plugin,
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

    public void addBooster(@NotNull UUID targetId, @NotNull Booster booster) {
        boolean offline = Bukkit.getPlayer(targetId) == null;
        if (offline) {
            final String targetServer = this.playerManager.getServerByPlayerId(targetId);
            if (targetServer != null) {
                INSTANCE.getRemoteEventBus().postToServer(
                        new RemoteBoosterAddEvent(RemoteBoosterTarget.PLAYER, targetId, booster),
                        targetServer
                );
                return;
            }
        }

        INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, ctx -> {
            final MLPPlayer player = this.playerManager.get(targetId, false);
            if (player == null) return;

            player.getBoosters().add(booster);
            if (offline)
                playerManager.saveValue(player);
        }));
    }


    public void addGlobalBooster(@NotNull Booster booster) {
        this.add(booster);

        INSTANCE.getRemoteEventBus().post(new RemoteBoosterAddEvent(RemoteBoosterTarget.GLOBAL, null, booster));
    }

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

    public void removePlayerBooster(@NotNull UUID targetId, @NotNull UUID boosterId) {
        boolean offline = Bukkit.getPlayer(targetId) == null;
        if (offline) {
            final String targetServer = this.playerManager.getServerByPlayerId(targetId);
            if (targetServer != null) {
                INSTANCE.getRemoteEventBus().postToServer(
                        new RemoteBoosterRemoveEvent(RemoteBoosterTarget.PLAYER, targetId, boosterId),
                        targetServer
                );
                return;
            }
        }

        INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, ctx -> {
            final MLPPlayer player = this.playerManager.get(targetId, false);
            if (player == null) return;

            player.getBoosters().removeIf(booster -> booster.getUuid().equals(boosterId));
            if (offline)
                playerManager.saveValue(player);
        }));
    }

    public void getPlanetBoosters(@NotNull UUID targetId, @NotNull Consumer<@NotNull Set<@NotNull Booster>> callback) {
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = this.playerManager.getPlanetIdForPlayer(targetId);

            final String targetServer = this.remotePlanetManager.getServerByPlanetId(planetId);
            if (targetServer != null) {
                final RemotePlanetData data = this.remotePlanetManager.getPlanetDataByPlanetId(planetId);
                callback.accept(data.getBoosters());
                return;
            }

            final PlanetData planetData = this.planetDataManager.get(planetId, false);
            if (planetData == null) return;

            final Set<Booster> boosters = planetData.getBoosters();
            this.removeExpiredBoosters(boosters);
            callback.accept(boosters);
        }));
    }

    public float getGlobalBooster(@NotNull BoosterType type) {
        this.removeExpiredGlobalBoosters();
        return this.getMultiplier(type, this.getSet());
    }

    public float getMultiplier(@NotNull BoosterType boosterType, @NotNull Collection<@NotNull Booster> boosters) {
        return (float) boosters.stream()
                .filter(booster -> booster.getType() == boosterType)
                .mapToDouble(Booster::getMultiplier)
                .sum();
    }

    public float getPlanetBooster(@NotNull UUID playerId, @NotNull BoosterType boosterType) {
        final UUID planetId = this.playerManager.getPlanetIdForPlayer(playerId);
        final String targetServer = this.remotePlanetManager.getServerByPlanetId(planetId);
        if (targetServer != null) {
            final RemotePlanetData data = this.remotePlanetManager.getPlanetDataByPlanetId(planetId);
            return this.getMultiplier(boosterType, data.getBoosters());
        }

        final PlanetData planetData = this.planetDataManager.get(planetId, false);
        if (planetData == null) return 0.0f;

        final Set<Booster> boosters = planetData.getBoosters();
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
