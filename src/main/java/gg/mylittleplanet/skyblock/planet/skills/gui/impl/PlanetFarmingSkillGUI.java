package gg.mylittleplanet.skyblock.planet.skills.gui.impl;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.impl.crops_farmed.CropsFarmedSource;
import gg.mylittleplanet.skyblock.planet.skills.SkillLevelManager;
import gg.mylittleplanet.skyblock.planet.skills.gui.PlanetBaseSkillGUI;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class PlanetFarmingSkillGUI extends PlanetBaseSkillGUI {

    private final @NotNull CropsFarmedSource source;
    public PlanetFarmingSkillGUI(@NotNull PlanetData planetData) {
        super("Farming Skill");
        this.source = (CropsFarmedSource) planetData.getPointsSource(PlanetPointsSourceType.CROPS_FARMED);
    }

    @Override
    protected void fill() {
        for (Map.Entry<Material, PlanetGlobalConfig.Skills.SkillConfig> entry : PlanetGlobalConfig.Skills.CROPS_FARMED_CONFIG.entrySet()) {
            final int blocks = this.source.getCropsFarmed().getOrDefault(entry.getKey().name(), 0);
            final SkillLevelManager levelManager = entry.getValue().levelManager();
            final SkillLevelManager.LevelInfo level = levelManager.getLevel(blocks);
            final int nextXp = levelManager.has(level.level()) ? levelManager.get(level.level() + 1).xp() : level.data().xp();

            this.outlinePane.addItem(new GuiItem(entry.getValue().item().setTagResolvers(
                    Placeholder.parsed("points", blocks + ""),
                    Placeholder.parsed("level", level.level() + ""),
                    Placeholder.parsed("next_points", nextXp + ""),
                    Placeholder.parsed("bar", levelManager.getProgressBar(blocks))
            ).build()));
        }
    }
}
