package gg.mylittleplanet.skyblock.player;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.Reference;
import gg.mylittleplanet.skyblock.planet.Planet;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

@Entity("players")
@Getter
@RequiredArgsConstructor
public class MLPPlayer {
    @Id
    private final @NotNull UUID playerId;
    private @NotNull String playerName;
    // A set of planets this player is a member of
    @Reference
    private @NotNull Set<@NotNull Planet> memberPlanets;
}
