package gg.mylittleplanet.skyblock.planet.skills.gui.impl;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken.BlocksBrokenSource;
import gg.mylittleplanet.skyblock.planet.skills.SkillLevelManager;
import gg.mylittleplanet.skyblock.planet.skills.gui.PlanetBaseSkillGUI;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class PlanetMiningSkillGUI extends PlanetBaseSkillGUI {

    private final @NotNull BlocksBrokenSource source;
    public PlanetMiningSkillGUI(@NotNull PlanetData planetData) {
        super("Mining Skill");
        this.source = (BlocksBrokenSource) planetData.getPointsSource(PlanetPointsSourceType.BLOCKS_BROKEN);
    }

    @Override
    protected void fill() {
        for (Map.Entry<Material, PlanetGlobalConfig.Skills.SkillConfig> entry : PlanetGlobalConfig.Skills.BLOCKS_BROKEN_CONFIG.entrySet()) {
            final int blocks = this.source.getBlocksBroken().getOrDefault(entry.getKey().name(), 0);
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
