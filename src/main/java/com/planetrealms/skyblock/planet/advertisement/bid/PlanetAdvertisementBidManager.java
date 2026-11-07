package com.planetrealms.skyblock.planet.advertisement.bid;

import com.planetrealms.commons.mongo.single.MongoSingleDataManager;
import com.planetrealms.morphia.Datastore;
import com.planetrealms.skyblock.planet.advertisement.PlanetAdvertisementEntry;
import com.planetrealms.skyblock.planet.advertisement.PlanetAdvertisementManager;
import com.planetrealms.skyblock.planet.advertisement.config.PlanetAdvertisementConfig;
import com.planetrealms.skyblock.planet.remote.communication.advertisement.PlanetAdvertisementUpdateNotification;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlanetAdvertisementBidManager extends MongoSingleDataManager<PlanetAdvertisementBidData> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetAdvertisementManager advertisementManager = INSTANCE.getPlanetAdvertisementManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    public PlanetAdvertisementBidManager(@NotNull Datastore datastore) {
        super(
                datastore,
                PlanetAdvertisementBidData.class
        );
    }

    public long getTopBid() {
        final PlanetAdvertisementBidData data = this.getData();
        if (data == null) return -1L;

        return data.getBids()
                .values()
                .stream()
                .mapToLong(Long::longValue)
                .max()
                .orElse(0);
    }

    public long getRemainingTime() {
        final PlanetAdvertisementBidData data = this.getData();
        if (data == null) return -1L;

        return data.getEndTimestamp() - System.currentTimeMillis();
    }

    public boolean isActive() {
        return this.getData() != null;
    }

    public void placeBid(@NotNull UUID planetId, long bid) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final PlanetAdvertisementBidData data = this.getData();
            if (data == null) return;

            final Map<UUID, Long> bids = data.getBids();
            bids.put(planetId, bids.getOrDefault(planetId, 0L) + bid);
        }));
    }

    public long getCurrentBid(@NotNull UUID planetId) {
        final PlanetAdvertisementBidData data = this.getData();
        if (data == null) return -1L;

        return data.getBids().getOrDefault(planetId, 0L);
    }

    public void tick() {
        final PlanetAdvertisementBidData data = this.getData();
        if (data == null) return;

        if (System.currentTimeMillis() >= data.getEndTimestamp())
            this.finishBids();
    }

    /**
     * This bid system works on a race system.
     * When the timer reaches zero, servers will attempt to delete the data.
     * Only one server is guaranteed to get it because of how MongoDB works.
     * The server that managed to delete it processes the bid data, and resets the timer.
     */
    public void finishBids() {
        final PlanetAdvertisementBidData data = this.getData();
        if (data == null) return;
        final Map<UUID, Long> bids = new HashMap<>(data.getBids()); // clone the map

        // don't sort until we confirm that we got the deletion, saves performance
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final boolean result = this.delete();

            if (!result)
                return; // we didn't get the deletion, therefore do nothing and await for the server that got it to send its data

            final List<PlanetAdvertisementEntry> entries = bids.entrySet()
                    .stream()
                    .sorted(Map.Entry.comparingByValue(Collections.reverseOrder(Comparator.comparingLong(Long::longValue))))
                    .limit(PlanetAdvertisementConfig.MAX_AD_SPOTS.get())
                    .map(entry -> new PlanetAdvertisementEntry(
                            entry.getKey(),
                            this.playerManager.getPlayerNameByIdSafe(entry.getKey()),
                            entry.getValue()
                    ))
                    .toList();

            this.advertisementManager.replace(entries);

            final PlanetAdvertisementBidData newData = this.createNewData();
            INSTANCE.getCommunicator().broadcast(new PlanetAdvertisementUpdateNotification(
                    newData.getEndTimestamp(),
                    entries
            ));

            this.set(newData);
        }));
    }

    @Override
    public boolean loadAction() {
        final boolean result = super.loadAction();
        if (result) return true;

        final PlanetAdvertisementBidData newData = this.createNewData();
        final boolean createResult = this.createIfNotExists(newData);
        this.taskScheduler.schedule(Tasks.laterAsync(INSTANCE, 40L, ctx -> { // Remote event bus is not available when the server starts
            if (createResult)
                INSTANCE.getCommunicator().broadcast(new PlanetAdvertisementUpdateNotification(
                        newData.getEndTimestamp(),
                        Collections.emptyList()
                ));
        }));

        return createResult;
    }

    private PlanetAdvertisementBidData createNewData() {
        return new PlanetAdvertisementBidData(System.currentTimeMillis() + PlanetAdvertisementConfig.AD_TIME.get());
    }
}
