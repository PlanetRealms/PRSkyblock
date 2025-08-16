package gg.mylittleplanet.skyblock.planet.points.source;

import gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken.BlocksBrokenSource;
import gg.mylittleplanet.skyblock.planet.points.source.impl.crops_farmed.CropsFarmedSource;
import gg.mylittleplanet.skyblock.planet.points.source.impl.entity_kills.EntityKillsSource;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

@RequiredArgsConstructor
@Getter
public enum PlanetPointsSourceType {
    BLOCKS_BROKEN(BlocksBrokenSource::new),
    ENTITY_KILLS(EntityKillsSource::new),
    CROPS_FARMED(CropsFarmedSource::new);

    private final @NotNull Supplier<? extends @NotNull PlanetPointsSource<?>> newSourceSupplier;
}
