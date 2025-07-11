package gg.mylittleplanet.skyblock.player;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.Reference;
import gg.mylittleplanet.skyblock.planet.Planet;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity("players")
@Getter
@Setter
@AllArgsConstructor
public class MLPPlayer {
    @Id
    private final @NotNull UUID playerId;
    // FIXME always set the name on player join
    private @NotNull String playerName;
    // A set of planets this player is a member of
    @Reference
    private @NotNull Set<@NotNull Planet> memberPlanets;

    public MLPPlayer(@NotNull UUID playerId) {
        this.playerId = playerId;
        this.playerName = "";
        this.memberPlanets = new HashSet<>();
    }
}
