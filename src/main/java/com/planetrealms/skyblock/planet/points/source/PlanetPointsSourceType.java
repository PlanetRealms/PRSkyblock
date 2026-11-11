package com.planetrealms.skyblock.planet.points.source;

import com.planetrealms.skyblock.leaderboard.LeaderboardType;
import com.planetrealms.skyblock.planet.points.source.impl.blocks_broken.BlocksBrokenSource;
import com.planetrealms.skyblock.planet.points.source.impl.crops_farmed.CropsFarmedSource;
import com.planetrealms.skyblock.planet.points.source.impl.entity_kills.EntityKillsSource;
import com.planetrealms.skyblock.planet.points.source.impl.fish_caught.FishCaughtSource;
import com.planetrealms.skyblock.planet.points.source.impl.items_smelted.ItemsSmeltedSource;
import com.planetrealms.skyblock.planet.points.source.impl.logs_chopped.LogsChoppedSource;
import com.planetrealms.skyblock.planet.points.source.impl.mobs_tamed.MobsTamedSource;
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
    FISH_CAUGHT(FishCaughtSource::new),
    ITEMS_SMELTED(ItemsSmeltedSource::new),
    MOBS_TAMED(MobsTamedSource::new),
    LOGS_CHOPPED(LogsChoppedSource::new);

    private final @NotNull Supplier<? extends @NotNull PlanetPointsSource<?>> newSourceSupplier;

    // for some reason if you specify the skill type in the constructor it doesn't work?
    public @NotNull LeaderboardType getLeaderboardType() {
        return switch (this) {
            case CROPS_FARMED -> LeaderboardType.PLANET_FARMING;
            case ENTITY_KILLS -> LeaderboardType.PLANET_HUNTING;
            case BLOCKS_BROKEN -> LeaderboardType.PLANET_MINING;
            case FISH_CAUGHT -> LeaderboardType.PLANET_FISHING;
            case ITEMS_SMELTED -> LeaderboardType.PLANET_SMELTING;
            case MOBS_TAMED -> LeaderboardType.PLANET_TAMING;
            case LOGS_CHOPPED -> LeaderboardType.PLANET_WOODCUTTING;
        };
    }
}
