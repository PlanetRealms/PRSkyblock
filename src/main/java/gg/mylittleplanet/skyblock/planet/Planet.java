package gg.mylittleplanet.skyblock.planet;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RequiredArgsConstructor
@Getter
public class Planet {
    // the same UUID as the owner's player UUID
    private final @NotNull UUID planetId;
    private @NotNull Map<@NotNull UUID, @NotNull Location> savedPlayerLocations;
    private @NotNull Set<@NotNull UUID> members;
}