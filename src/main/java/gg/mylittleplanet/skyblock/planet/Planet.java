package gg.mylittleplanet.skyblock.planet;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Entity("planets")
@RequiredArgsConstructor
@Getter
public class Planet {
    // the same UUID as the owner's player UUID
    @Id
    private final @NotNull UUID planetId;
    private @NotNull Map<@NotNull UUID, @NotNull Location> savedPlayerLocations;
    private @NotNull Set<@NotNull UUID> members;
    // if null the planet doesn't have any public warp
    private final @Nullable PlanetSpawn planetSpawn;
    private int planetPoints;
    private int planetLevel;
}