package gg.mylittleplanet.skyblock.planet.points.source;

import gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken.BlocksBrokenSource;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

@RequiredArgsConstructor
@Getter
public enum PlanetPointsSourceType {
    BLOCKS_BROKEN(BlocksBrokenSource::new);

    private final @NotNull Supplier<? extends @NotNull PlanetPointsSource<?>> newSourceSupplier;
}
