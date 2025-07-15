package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.toolkit.data.DataMapManager;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Holds an in-memory cache of other servers and the planets they are currently managing (have loaded).
 * This is useful when we want to check if a planet is already loaded on another server
 */
@RequiredArgsConstructor
public class RemotePlanetManager extends DataMapManager<String, Set<UUID>> {
    private final @NotNull RemotePlanetMessenger messenger;

    /**
     * Adds a UUID to the set of UUIDs associated with the given key.
     *
     * @param key   the key to associate the UUID with
     * @param value the UUID to add
     * @return true if the UUID was added, false if it was already present
     */
    public boolean add(@NotNull String key, @NotNull UUID value) {
        return this.getOrAdd(key, HashSet::new).add(value);
    }

    /**
     * Removes a UUID from the set of UUIDs associated with the given key.
     * If the set becomes empty after removal, the key is also removed from the map.
     *
     * @param key   the key to remove the UUID from
     * @param value the UUID to remove
     * @return true if the UUID was removed, false if it was not present
     */
    public boolean remove(@NotNull String key, @NotNull UUID value) {
        final Set<UUID> uuids = this.get(key);
        if (uuids == null) return false;
        boolean removed = uuids.remove(value);
        if (uuids.isEmpty())
            this.remove(key);
        return removed;
    }

    /**
     * Checks if a planet with the given ID is already managed by a different server.
     *
     * @param value the UUID of the planet to check
     * @return true if the planet is already managed by a remote server, false otherwise
     */
    public boolean hasValue(@NotNull UUID value) {
        return this.getValues().stream()
                .anyMatch(set -> set.contains(value));
    }


    /**
     * Retrieves the key associated with a given UUID.
     *
     * @param value the UUID to look for
     * @return the key if found, null otherwise
     */
    public @Nullable String getByValue(@NotNull UUID value) {
        return this.getKeys().stream()
                .filter(key -> this.get(key).contains(value))
                .findFirst()
                .orElse(null);
    }


    public void joinRemotePlanet(@NotNull Player player, @NotNull String remoteServer, @NotNull UUID planetId) {
        messenger.sendToServer(player, remoteServer);
        // FIXME send rabbit event along with it to make the player join the planet when he connects
    }

    public void warpToRemotePlanet(@NotNull Player player, @NotNull String remoteServer, @NotNull UUID planetId) {
        messenger.sendToServer(player, remoteServer);
        // FIXME send rabbit event along with it to make the player warp to the planet when he connects
    }
}
