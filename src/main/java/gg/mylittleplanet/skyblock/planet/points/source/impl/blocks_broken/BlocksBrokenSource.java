package gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken;

import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSource;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.skills.SkillLevelManager;
import gg.mylittleplanet.skyblock.planet.skills.event.PlanetSkillLevelUpEvent;
import lombok.Getter;
import org.apache.commons.lang.WordUtils;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

import static gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig.Skills.BLOCKS_BROKEN_CONFIG;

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
        return blocksBroken.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    @Override
    public void addPoints(@NotNull PlanetData data, @NotNull BlocksBrokenContext context) {
        final Material material = context.getMaterial();
        final int points = context.getPoints();

        final SkillLevelManager levelManager = BLOCKS_BROKEN_CONFIG.get(material).levelManager();

        final int previous = this.blocksBroken.getOrDefault(material.name(), 0);
        final int previousLevel = levelManager.getLevel(previous).level();

        final int newXp = previous + points;
        final int newLevel = levelManager.getLevel(newXp).level();

        this.tryLevelUp(
                data,
                previousLevel,
                newLevel,
                PlanetSkillLevelUpEvent.SkillType.MINING,
                WordUtils.capitalizeFully(material.name().replace("_", " "))
        );

        this.blocksBroken.put(material.name(), newXp);
    }
}
