package com.planetrealms.skyblock.planet.points.source;

import com.planetrealms.skyblock.planet.points.source.impl.blocks_broken.BlocksBrokenSource;
import com.planetrealms.skyblock.planet.points.source.impl.crops_farmed.CropsFarmedSource;
import com.planetrealms.skyblock.planet.points.source.impl.entity_kills.EntityKillsSource;
import com.planetrealms.skyblock.planet.points.source.impl.fish_caught.FishCaughtSource;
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
}
