package gg.mylittleplanet.skyblock.planet.data;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

@Entity("planets")
@Getter
@AllArgsConstructor
public class PlanetData {
    // the same UUID as the owner's player UUID
    @Id
    private final @NotNull UUID planetId;
    private final @NotNull String templateName;
    private final @NotNull Map<@NotNull UUID, @NotNull Location> savedPlayerLocations;
    private final @NotNull Set<@NotNull UUID> members;
    // if null the planet doesn't have any public warp
    private final @Nullable PlanetSpawn planetSpawn;
    private int planetPoints;
    // used to determine next upgrade
    private int planetLevel;

    public PlanetData(@NotNull UUID planetId, @NotNull String templateName) {
        this.planetId = planetId;
        this.templateName = templateName;
        this.savedPlayerLocations = new HashMap<>();
        this.members = new HashSet<>();
        this.planetSpawn = null; // No public warp by default
        this.planetPoints = 0;
        this.planetLevel = 0;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof PlanetData that)) return false;
        return planetId.equals(that.planetId);
    }
}