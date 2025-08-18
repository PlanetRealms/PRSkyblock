package gg.mylittleplanet.skyblock.planet.points.source.impl.crops_farmed;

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

import static gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig.Skills.CROPS_FARMED_CONFIG;

@Getter
public class CropsFarmedSource extends PlanetPointsSource<CropsFarmedContext> {
    private final @NotNull Map<@NotNull String, @NotNull Integer> cropsFarmed;

    public CropsFarmedSource() {
        super(PlanetPointsSourceType.CROPS_FARMED);
        this.cropsFarmed = new HashMap<>();
    }

    public CropsFarmedSource(@NotNull Map<@NotNull String, @NotNull Integer> blocksBroken) {
        super(PlanetPointsSourceType.CROPS_FARMED);
        this.cropsFarmed = blocksBroken;
    }

    @Override
    public int getTotalPoints() {
        return this.cropsFarmed.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    @Override
    public void addPoints(@NotNull PlanetData data, @NotNull CropsFarmedContext context) {
        final Material material = context.getMaterial();
        final int points = context.getPoints();

        final SkillLevelManager levelManager = CROPS_FARMED_CONFIG.get(material).levelManager();

        final int previous = this.cropsFarmed.getOrDefault(material.name(), 0);
        final int previousLevel = levelManager.getLevel(previous).level();

        final int newXp = previous + points;
        final int newLevel = levelManager.getLevel(newXp).level();

        this.tryLevelUp(
                data,
                previousLevel,
                newLevel,
                PlanetSkillLevelUpEvent.SkillType.FARMING,
                WordUtils.capitalizeFully(material.name().replace("_", " "))
        );

        this.cropsFarmed.put(material.name(), newXp);
    }
}
