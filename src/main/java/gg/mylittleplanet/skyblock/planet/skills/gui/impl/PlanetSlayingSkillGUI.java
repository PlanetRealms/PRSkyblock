package gg.mylittleplanet.skyblock.planet.skills.gui.impl;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.impl.entity_kills.EntityKillsSource;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlayerPointStats;
import gg.mylittleplanet.skyblock.planet.skills.SkillConfig;
import gg.mylittleplanet.skyblock.planet.skills.SkillSubtypeConfig;
import gg.mylittleplanet.skyblock.planet.skills.SkillType;
import gg.mylittleplanet.skyblock.planet.skills.gui.PlanetBaseSkillGUI;
import gg.mylittleplanet.skyblock.planet.skills.level.SkillLevelManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class PlanetSlayingSkillGUI extends PlanetBaseSkillGUI {
    private final @NotNull EntityKillsSource source;

    public PlanetSlayingSkillGUI(@NotNull PlanetPoints points) {
        super("Slaying Skill");
        this.source = (EntityKillsSource) points.getSource(PlanetPointsSourceType.ENTITY_KILLS);
    }

    @Override
    protected void fill() {
        final SkillConfig skillConfig = MLPSkyblock.INSTANCE.getSkillManager().get(SkillType.SLAYING);
        for (Map.Entry<String, SkillSubtypeConfig> entry : skillConfig.subtypeConfigs().entrySet()) {
            final PlayerPointStats stats = this.source.getStatForKey(entry.getKey());

            final int kills = stats.getCount();
            final int points = stats.getPoints();

            final SkillLevelManager levelManager = entry.getValue().levelManager();
            final SkillLevelManager.LevelInfo level = levelManager.getLevel(kills);
            final int nextLevel = level.level() + 1;
            final int nextXp = levelManager.has(nextLevel) ? levelManager.get(nextLevel).xp() : level.data().xp();

            this.outlinePane.addItem(new GuiItem(entry.getValue().item().clone()
                    .setTagResolvers(
                            Placeholder.parsed("count", kills + ""),
                            Placeholder.parsed("points", points + ""),
                            Placeholder.parsed("level", level.level() + ""),
                            Placeholder.parsed("next_points", nextXp + ""),
                            Placeholder.parsed("bar", levelManager.getProgressBar(kills))
                    )
                    .build()
            ));
        }
    }
}
