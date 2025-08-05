package gg.mylittleplanet.skyblock.planet.data;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.morphia.annotations.Id;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.bin.BinnedItem;
import gg.mylittleplanet.skyblock.planet.bin.PlanetBinGUI;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfig;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfigManager;
import gg.mylittleplanet.skyblock.planet.member.home.PlanetMemberHome;
import gg.mylittleplanet.skyblock.planet.member.PlanetMember;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsContext;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSource;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingImpl;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.*;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.*;

/**
 * Represents the modifiable data of a planet.
 * This class is what's stored in the database for each planet when it's not in use.
 */
@Entity(value = "planets", useDiscriminator = false)
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PlanetData {
    // the same UUID as the owner's player UUID
    @Id
    private @NotNull UUID planetId;
    private @NotNull String templateName;
    private @NotNull HashMap<@NotNull UUID, @NotNull LocationData> savedPlayerLocations;
    private @NotNull HashMap<@NotNull UUID, @NotNull ArrayList<@NotNull PlanetMemberHome>> memberHomes;
    private @NotNull HashMap<@NotNull UUID, @NotNull PlanetMember> members;
    private static final int MAX_BINNED_ITEMS = 45;
    private @NotNull ArrayList<@NotNull BinnedItem> binnedItems;
    private transient final Object binnedItemsLock = new Object();
    // will be set later when the planet world is created
    private LocationData planetHomeLocation;
    private @NotNull PlanetPoints planetPoints;
    // used to determine next upgrade
    private int planetLevel;
    private @NotNull HashMap<@NotNull PlanetSettingImpl, @NotNull AbstractSetting<?>> settings;

    public PlanetData(@NotNull UUID planetId, @NotNull String templateName) {
        this.planetId = planetId;
        this.templateName = templateName;
        this.savedPlayerLocations = new HashMap<>();
        this.members = new HashMap<>();
        this.binnedItems = new ArrayList<>();
        this.planetHomeLocation = null;
        this.planetPoints = new PlanetPoints();
        this.planetLevel = 0;
        this.settings = new HashMap<>();
    }

    public void setPlanetHomeLocation(@NotNull LocationData planetHomeLocation) {
        this.planetHomeLocation = planetHomeLocation;

        // Notify the remote event bus about the update
        final RemoteEventBus remoteEventBus = MLPSkyblock.INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(this)));
    }

    public <T extends PlanetPointsContext> void addPoints(@NotNull PlanetPointsSourceType source, @NotNull T context) {
        planetPoints.addPoints(source, context);

        final RemoteEventBus remoteEventBus = MLPSkyblock.INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(this)));
    }

    public int getPointsForSource(@NotNull PlanetPointsSourceType source) {
        return planetPoints.getPointsForSource(source);
    }

    public @Nullable PlanetPointsSource<?> getPointsSource(@NotNull PlanetPointsSourceType source) {
        return planetPoints.getSources().get(source);
    }

    public int getTotalPoints() {
        return planetPoints.getTotalPoints();
    }

    public void setPlanetLevel(int planetLevel) {
        this.planetLevel = planetLevel;

        // Notify the remote event bus about the update
        final RemoteEventBus remoteEventBus = MLPSkyblock.INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(this)));
    }

    @SuppressWarnings("unchecked")
    public <T> AbstractSetting<T> getSetting(@NotNull PlanetSettingImpl settingImpl) {
        final AbstractSetting<T> setting = (AbstractSetting<T>) settings.get(settingImpl);
        if (setting == null) {
            final AbstractSetting<T> newSetting = (AbstractSetting<T>) settingImpl.getDefaultValueSupplier().get();
            settings.put(settingImpl, newSetting);
            return newSetting;
        }

        return setting;
    }

    @Unmodifiable
    public @NotNull Set<@NotNull UUID> getMembersUUIDs(boolean includeOwner) {
        final Set<UUID> allMembers = new HashSet<>(members.keySet());
        if (includeOwner)
            allMembers.add(planetId); // Include the owner
        return Set.copyOf(allMembers);
    }

    public @NotNull Set<@NotNull Player> getOnlineMembers(boolean includeOwner) {
        final Set<Player> onlineMembers = new HashSet<>();
        for (UUID memberId : this.getMembersUUIDs(includeOwner)) {
            final Player onlinePlayer = Bukkit.getPlayer(memberId);
            if (onlinePlayer == null) continue;

            onlineMembers.add(onlinePlayer);
        }
        if (includeOwner) {
            final Player owner = Bukkit.getPlayer(planetId);
            if (owner != null)
                onlineMembers.add(owner);
        }
        return onlineMembers;
    }

    public @NotNull PlanetConfig getPlanetConfig() {
        final PlanetConfigManager planetConfigManager = MLPSkyblock.INSTANCE.getPlanetConfigManager();

        return planetConfigManager.getOrThrow(templateName,
                () -> new IllegalStateException("Planet config not found for template world: " + templateName)
        );
    }

    public void addItemToBin(@NotNull BinnedItem item) {
        final TaskScheduler taskScheduler = MLPSkyblock.INSTANCE.getTaskScheduler();

        taskScheduler.schedule(Tasks.async(MLPSkyblock.INSTANCE, ctx -> {
            PlanetBinGUI.filterBinnedItems(this);

            synchronized (binnedItemsLock) {
                if (binnedItems.size() >= MAX_BINNED_ITEMS) {
                    // Sort by expiration timestamp in descending order (most recent first)
                    List<BinnedItem> sortedItems = new ArrayList<>(binnedItems);
                    sortedItems.sort(Comparator.comparingLong(BinnedItem::expiration).reversed());

                    // Calculate how many items to remove
                    int itemsToRemove = binnedItems.size() - MAX_BINNED_ITEMS + 1;

                    // Remove the items with the most recent expiration dates
                    for (int i = 0; i < itemsToRemove; i++) {
                        binnedItems.remove(sortedItems.get(i));
                    }
                }

                binnedItems.add(item);
            }
        }));
    }

    public @Nullable PlanetMemberHome getPlayerPlanetHome(@NotNull UUID playerId, @NotNull String homeName) {
        if (!memberHomes.containsKey(playerId))
            return null; // No homes set for this player

        return memberHomes.get(playerId).stream()
                .filter(home -> home.getName().equalsIgnoreCase(homeName))
                .findFirst()
                .orElse(null); // Return null if no home with the given name exists
    }

    public void addPlayerPlanetHome(@NotNull UUID playerId, @NotNull PlanetMemberHome home) {
        memberHomes.computeIfAbsent(playerId, k -> new ArrayList<>()).add(home);

        // Notify the remote event bus about the update
        final RemoteEventBus remoteEventBus = MLPSkyblock.INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(this)));
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof PlanetData that)) return false;
        return planetId.equals(that.planetId);
    }
}