package gg.mylittleplanet.skyblock.planet.remote.planet;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Represents a limited view of planet data, primarily used for sending data about the planet
 * to other servers or clients without sending the entire planet data.
 */
@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class RemotePlanetData {
    private final @NotNull UUID planetId;
    private final boolean publicHome;
    private final @NotNull Set<@NotNull UUID> members = new HashSet<>();

    public static @NotNull RemotePlanetData of(@NotNull PlanetInstance planetInstance) {
        return of(planetInstance.getPlanetData());
    }

    public static @NotNull RemotePlanetData of(@NotNull PlanetData planetData) {
        return new RemotePlanetData(
                planetData.getPlanetId(),
                planetData.getPlanetHome() != null
        );
    }

    @Unmodifiable
    public @NotNull Set<@NotNull UUID> getMembers(boolean includeOwner) {
        if (includeOwner) {
            Set<UUID> allMembers = new HashSet<>(members);
            allMembers.add(planetId); // Include the owner
            return Set.copyOf(allMembers);
        }
        return Set.copyOf(members);
    }

}
