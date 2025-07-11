package gg.mylittleplanet.skyblock.planet.data;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

@Entity("planets")
@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PRIVATE)  // Add this annotation
public class PlanetData {
    // the same UUID as the owner's player UUID
    @Id
    private @NotNull UUID planetId;
    private @NotNull String templateName;
    // FIXME is never set
    private @NotNull Map<@NotNull UUID, @NotNull Location> savedPlayerLocations;
    private @NotNull Set<@NotNull UUID> members;
    // if null the planet doesn't have any public warp
    private @Nullable PlanetWarp planetWarp;
    private int planetPoints;
    // used to determine next upgrade
    private int planetLevel;

    public PlanetData(@NotNull UUID planetId, @NotNull String templateName) {
        this.planetId = planetId;
        this.templateName = templateName;
        this.savedPlayerLocations = new HashMap<>();
        this.members = new HashSet<>();
        this.planetWarp = null; // No public warp by default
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