package gg.mylittleplanet.skyblock.planet.skills.gui.impl;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.impl.entity_kills.EntityKillsSource;
import gg.mylittleplanet.skyblock.planet.skills.SkillLevelManager;
import gg.mylittleplanet.skyblock.planet.skills.gui.PlanetBaseSkillGUI;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class PlanetSlayingSkillGUI extends PlanetBaseSkillGUI {

    private final @NotNull EntityKillsSource source;
    public PlanetSlayingSkillGUI(@NotNull PlanetData planetData) {
        super("Slaying Skill");
        this.source = (EntityKillsSource) planetData.getPointsSource(PlanetPointsSourceType.ENTITY_KILLS);
    }

    @Override
    protected void fill() {
        for (Map.Entry<EntityType, PlanetGlobalConfig.Skills.SkillConfig> entry : PlanetGlobalConfig.Skills.ENTITY_KILLS_CONFIG.entrySet()) {
            final int kills = this.source.getEntityKills().getOrDefault(entry.getKey().name(), 0);
            final SkillLevelManager levelManager = entry.getValue().levelManager();
            final SkillLevelManager.LevelInfo level = levelManager.getLevel(kills);
            final int nextXp = levelManager.has(level.level()) ? levelManager.get(level.level() + 1).xp() : level.data().xp();

            this.outlinePane.addItem(new GuiItem(entry.getValue().item().setTagResolvers(
                    Placeholder.parsed("points", kills + ""),
                    Placeholder.parsed("level", level.level() + ""),
                    Placeholder.parsed("next_points", nextXp + ""),
                    Placeholder.parsed("bar", levelManager.getProgressBar(kills))
            ).build()));
        }
    }
}
