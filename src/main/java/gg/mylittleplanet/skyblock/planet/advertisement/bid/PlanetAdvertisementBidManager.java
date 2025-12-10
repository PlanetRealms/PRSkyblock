package gg.mylittleplanet.skyblock.planet.advertisement.bid;

import gg.mylittleplanet.commons.mongo.single.MongoSingleDataManager;
import gg.mylittleplanet.morphia.Datastore;
import gg.mylittleplanet.skyblock.planet.advertisement.PlanetAdvertisementEntry;
import gg.mylittleplanet.skyblock.planet.advertisement.PlanetAdvertisementManager;
import gg.mylittleplanet.skyblock.planet.advertisement.config.PlanetAdvertisementConfig;
import gg.mylittleplanet.skyblock.planet.remote.event.advertisement.RemotePlanetAdvertisementUpdateEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetAdvertisementBidManager extends MongoSingleDataManager<PlanetAdvertisementBidData> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetAdvertisementManager advertisementManager = INSTANCE.getPlanetAdvertisementManager();

    public PlanetAdvertisementBidManager(@NotNull Datastore datastore) {
        super(
                datastore,
                PlanetAdvertisementBidData.class
        );
    }

    /**
     * Get the current top bid.
     * @return Top bid or -1 if bids are closed.
     */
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

    /**
     * Get the remaining time for bidding.
     * @return Remaining time or -1 if bids are closed.
     */
    public long getRemainingTime() {
        final PlanetAdvertisementBidData data = this.getData();
        if (data == null) return -1L;

        return data.getEndTimestamp() - System.currentTimeMillis();
    }

    /**
     * Get if bids are active.
     * @return True if bids are active, false otherwise
     */
    public boolean isActive() {
        return this.getData() != null;
    }

    /**
     * Place a bid on behalf of a planet.
     * @param planetId Planet ID to place a bid for
     * @param bid Bid amount
     * @implNote This is ALWAYS done in sync, to avoid concurrency issues.
     */
    public void placeBid(@NotNull UUID planetId, long bid) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final PlanetAdvertisementBidData data = this.getData();
            if (data == null) return;

            final Map<UUID, Long> bids = data.getBids();
            bids.put(planetId, bids.getOrDefault(planetId, 0L) + bid);
        }));
    }

    /**
     * Get the current bid for a planet.
     * @param planetId Planet ID
     * @return Current bid, -1 if bids are closed.
     */
    public long getCurrentBid(@NotNull UUID planetId) {
        final PlanetAdvertisementBidData data = this.getData();
        if (data == null) return -1L;

        return data.getBids().getOrDefault(planetId, 0L);
    }

    /**
     * Tick the bid manager. If it hits 0, it'll try to restart.
     */
    public void tick() {
        final PlanetAdvertisementBidData data = this.getData();
        if (data == null) return;

        if (System.currentTimeMillis() >= data.getEndTimestamp())
            this.finishBids();
    }

    /**
     * Finish the bids. This is a race system, the first server that manages to get the deletion will
     * handle the data reset. Which server gets the deletion is not guaranteed at all.
     */
    public void finishBids() {
        final PlanetAdvertisementBidData data = this.getData();
        if (data == null) return;
        final Map<UUID, Long> bids = new HashMap<>(data.getBids()); // clone the map
        this.set(null); // we delete the data locally until it's available again
        // don't sort until we confirm that we got the deletion, saves performance
        this.delete().thenAccept(result -> {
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
            INSTANCE.getRemoteEventBus().post(new RemotePlanetAdvertisementUpdateEvent(
                    newData.getEndTimestamp(),
                    entries
            ));

            this.set(newData);
        });
    }

    /**
     * Loads the data. If it isn't created, it'll try to create a brand new one.
     * @return True if the data was loaded successfully, false if it wasn't created and had to create it.
     */
    @Override
    public boolean loadAction() {
        final boolean result = super.loadAction();
        if (result) return true;

        final PlanetAdvertisementBidData newData = this.createNewData();
        this.createIfNotExists(newData).thenAccept(createResult -> {
           if (createResult)
               INSTANCE.getRemoteEventBus().post(new RemotePlanetAdvertisementUpdateEvent(
                       newData.getEndTimestamp(),
                       Collections.emptyList()
               ));
        });

        return false;
    }

    private PlanetAdvertisementBidData createNewData() {
        return new PlanetAdvertisementBidData(System.currentTimeMillis() + PlanetAdvertisementConfig.AD_TIME.get());
    }
}
