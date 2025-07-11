package gg.mylittleplanet.skyblock.player;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class MLPPlayer {
    private final @NotNull UUID playerId;
    private @NotNull String playerName;
    private @NotNull Set<@NotNull UUID> memberPlanets;

}
