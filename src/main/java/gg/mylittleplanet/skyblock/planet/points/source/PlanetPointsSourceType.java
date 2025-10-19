package gg.mylittleplanet.skyblock.planet.points.source;

import gg.mylittleplanet.skyblock.leaderboard.LeaderboardType;
import gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken.BlocksBrokenSource;
import gg.mylittleplanet.skyblock.planet.points.source.impl.crops_farmed.CropsFarmedSource;
import gg.mylittleplanet.skyblock.planet.points.source.impl.entity_kills.EntityKillsSource;
import gg.mylittleplanet.skyblock.planet.points.source.impl.fish_caught.FishCaughtSource;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

@RequiredArgsConstructor
@Getter
public enum PlanetPointsSourceType {
    BLOCKS_BROKEN(BlocksBrokenSource::new),
    ENTITY_KILLS(EntityKillsSource::new),
    CROPS_FARMED(CropsFarmedSource::new),
    FISH_CAUGHT(FishCaughtSource::new);

    private final @NotNull Supplier<? extends @NotNull PlanetPointsSource<?>> newSourceSupplier;

    // for some reason if you specify the skill type in the constructor it doesn't work?
    public @NotNull LeaderboardType getLeaderboardType() {
        return switch (this) {
            case CROPS_FARMED -> LeaderboardType.PLANET_FARMING;
            case ENTITY_KILLS -> LeaderboardType.PLANET_SLAYING;
            case BLOCKS_BROKEN -> LeaderboardType.PLANET_MINING;
            case FISH_CAUGHT -> LeaderboardType.PLANET_FISHING;
        };
    }
}
