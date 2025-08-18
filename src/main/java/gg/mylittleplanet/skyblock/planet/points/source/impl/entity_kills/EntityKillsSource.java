package gg.mylittleplanet.skyblock.planet.points.source.impl.entity_kills;

import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSource;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.skills.SkillLevelManager;
import gg.mylittleplanet.skyblock.planet.skills.event.PlanetSkillLevelUpEvent;
import lombok.Getter;
import org.apache.commons.lang.WordUtils;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

import static gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig.Skills.ENTITY_KILLS_CONFIG;

@Getter
public class EntityKillsSource extends PlanetPointsSource<EntityKillsContext> {
    private final @NotNull Map<@NotNull String, @NotNull Integer> entityKills;

    public EntityKillsSource() {
        super(PlanetPointsSourceType.ENTITY_KILLS);
        this.entityKills = new HashMap<>();
    }

    public EntityKillsSource(@NotNull Map<@NotNull String, @NotNull Integer> entityKills) {
        super(PlanetPointsSourceType.ENTITY_KILLS);
        this.entityKills = entityKills;
    }

    @Override
    public int getTotalPoints() {
        return this.entityKills.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    @Override
    public void addPoints(@NotNull PlanetData data, @NotNull EntityKillsContext context) {
        final EntityType entityType = context.getEntityType();
        final int points = context.getPoints();

        final SkillLevelManager levelManager = ENTITY_KILLS_CONFIG.get(entityType).levelManager();

        final int previous = this.entityKills.getOrDefault(entityType.name(), 0);
        final int previousLevel = levelManager.getLevel(previous).level();

        final int newXp = previous + points;
        final int newLevel = levelManager.getLevel(newXp).level();

        this.tryLevelUp(
                data,
                previousLevel,
                newLevel,
                PlanetSkillLevelUpEvent.SkillType.SLAYING,
                WordUtils.capitalizeFully(entityType.name().replace("_", " "))
        );

        this.entityKills.put(entityType.name(), newXp);
    }
}
