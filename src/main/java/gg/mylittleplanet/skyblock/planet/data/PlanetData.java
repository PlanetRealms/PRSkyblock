package gg.mylittleplanet.skyblock.planet.data;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import lombok.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

@Entity(value = "planets", useDiscriminator = false)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PlanetData {
    // the same UUID as the owner's player UUID
    @Id
    private @NotNull UUID planetId;
    private @NotNull String templateName;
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

    public @NotNull Set<@NotNull UUID> getMembers(boolean includeOwner) {
        if (includeOwner) {
            Set<UUID> allMembers = new HashSet<>(members);
            allMembers.add(planetId); // Include the owner
            return Set.copyOf(allMembers);
        }
        return Set.copyOf(members);
    }

    public @NotNull Set<@NotNull Player> getOnlineMembers(boolean includeOwner) {
        final Set<Player> onlineMembers = new HashSet<>();
        for (UUID memberId : members) {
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

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof PlanetData that)) return false;
        return planetId.equals(that.planetId);
    }
}