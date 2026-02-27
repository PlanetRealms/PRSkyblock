package gg.mylittleplanet.skyblock.planet.skills.gui.impl;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.impl.entity_kills.EntityKillsSource;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlayerPointStats;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillConfig;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillSubtypeConfig;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.skyblock.planet.skills.gui.PlanetBaseSkillGUI;
import gg.mylittleplanet.skyblock.planet.skills.level.PlanetSkillLevelManager;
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
        final PlanetSkillConfig skillConfig = MLPSkyblock.INSTANCE.getPlanetSkillManager().get(PlanetSkillType.SLAYING);
        for (Map.Entry<String, PlanetSkillSubtypeConfig> entry : skillConfig.subtypeConfigs().entrySet()) {
            final PlayerPointStats stats = this.source.getStatForKey(entry.getKey());

            final int kills = stats.getCount();
            final double points = stats.getPoints();

            final PlanetSkillLevelManager levelManager = entry.getValue().levelManager();
            final PlanetSkillLevelManager.LevelInfo level = levelManager.getLevel(kills);
            final int nextLevel = level.level() + 1;
            final int nextAmount = levelManager.getLastLevel() >= nextLevel
                    ? levelManager.get(nextLevel).amount()
                    : level.data().amount();

            this.outlinePane.addItem(new GuiItem(entry.getValue().item().clone()
                    .setTagResolvers(
                            Placeholder.parsed("count", kills + ""),
                            Placeholder.parsed("points", (int)points + ""),
                            Placeholder.parsed("level", level.level() + ""),
                            Placeholder.parsed("next_amount", nextAmount + ""),
                            Placeholder.parsed("bar", levelManager.getProgressBar(kills))
                    )
                    .build()
            ));
        }
    }
}
