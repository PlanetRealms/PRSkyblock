package gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSource;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

@Getter
public class BlocksBrokenSource extends PlanetPointsSource<BlocksBrokenContext> {
    private final @NotNull Map<@NotNull String, @NotNull Integer> blocksBroken;

    public BlocksBrokenSource() {
        super(PlanetPointsSourceType.BLOCKS_BROKEN);
        this.blocksBroken = new HashMap<>();
    }

    public BlocksBrokenSource(@NotNull Map<@NotNull String, @NotNull Integer> blocksBroken) {
        super(PlanetPointsSourceType.BLOCKS_BROKEN);
        this.blocksBroken = blocksBroken;
    }

    @Override
    public int getTotalPoints() {
        // FIXME right not all the blocks just give one point, we should change this
        //   with a config values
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
