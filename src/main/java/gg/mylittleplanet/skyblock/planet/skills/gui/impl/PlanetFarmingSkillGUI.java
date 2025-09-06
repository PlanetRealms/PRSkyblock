package gg.mylittleplanet.skyblock.planet.skills.gui.impl;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.impl.crops_farmed.CropsFarmedSource;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlayerPointStats;
import gg.mylittleplanet.skyblock.planet.skills.SkillSubtypeConfig;
import gg.mylittleplanet.skyblock.planet.skills.SkillType;
import gg.mylittleplanet.skyblock.planet.skills.gui.PlanetBaseSkillGUI;
import gg.mylittleplanet.skyblock.planet.skills.level.SkillLevelManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetFarmingSkillGUI extends PlanetBaseSkillGUI {
    private final @NotNull CropsFarmedSource source;

    public PlanetFarmingSkillGUI(@NotNull PlanetPoints points) {
        super("Farming Skill");
        this.source = (CropsFarmedSource) points.getSource(PlanetPointsSourceType.CROPS_FARMED);
    }

    @Override
    protected void fill() {
        for (Map.Entry<String, SkillSubtypeConfig> entry : INSTANCE.getSkillManager().get(SkillType.FARMING).subtypeConfigs().entrySet()) {
            final PlayerPointStats stats = this.source.getStatForKey(entry.getKey());

            final int blocks = stats.getCount();
            final int points = stats.getPoints();

            final SkillLevelManager levelManager = entry.getValue().levelManager();
            final SkillLevelManager.LevelInfo level = levelManager.getLevel(blocks);
            final int nextLevel = level.level() + 1;
            final int nextXp = levelManager.has(nextLevel) ? levelManager.get(nextLevel).xp() : level.data().xp();

            this.outlinePane.addItem(new GuiItem(entry.getValue().item().clone()
                    .setTagResolvers(
                            Placeholder.parsed("count", blocks + ""),
                            Placeholder.parsed("points", points + ""),
                            Placeholder.parsed("level", level.level() + ""),
                            Placeholder.parsed("next_points", nextXp + ""),
                            Placeholder.parsed("bar", levelManager.getProgressBar(blocks))
                    )
                    .build()
            ));
        }
    }
}
