package gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSource;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

@Getter
public class BlocksBrokenSource extends PlanetPointsSource<BlocksBrokenContext> {
    private final @NotNull Map<@NotNull String, @NotNull Integer> blocksBroken = new HashMap<>();

    @Override
    public int getTotalPoints() {
        return blocksBroken.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    @Override
    public void addPoints(@NotNull BlocksBrokenContext context) {
        final String blockType = context.getMaterial();
        final int points = context.getPoints();

        blocksBroken.merge(blockType, points, Integer::sum);
    }
}
