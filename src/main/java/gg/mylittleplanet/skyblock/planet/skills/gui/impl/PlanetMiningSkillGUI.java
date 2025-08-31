package gg.mylittleplanet.skyblock.planet.skills.gui.impl;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken.BlocksBrokenSource;
import gg.mylittleplanet.skyblock.planet.skills.SkillSubtypeConfig;
import gg.mylittleplanet.skyblock.planet.skills.SkillType;
import gg.mylittleplanet.skyblock.planet.skills.gui.PlanetBaseSkillGUI;
import gg.mylittleplanet.skyblock.planet.skills.level.SkillLevelManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class PlanetMiningSkillGUI extends PlanetBaseSkillGUI {
    private final @NotNull BlocksBrokenSource source;

    public PlanetMiningSkillGUI(@NotNull PlanetPoints points) {
        super("Mining Skill");
        this.source = (BlocksBrokenSource) points.getSource(PlanetPointsSourceType.BLOCKS_BROKEN);
    }

    @Override
    protected void fill() {
        for (Map.Entry<String, SkillSubtypeConfig> entry : MLPSkyblock.INSTANCE.getSkillManager().get(SkillType.MINING).subtypeConfigs().entrySet()) {
            final int blocks = this.source.getStatForKey(entry.getKey()).getCount();
            final SkillLevelManager levelManager = entry.getValue().levelManager();
            final SkillLevelManager.LevelInfo level = levelManager.getLevel(blocks);
            final int nextXp = levelManager.has(level.level()) ? levelManager.get(level.level() + 1).xp() : level.data().xp();

            this.outlinePane.addItem(new GuiItem(entry.getValue().item().clone()
                    .setTagResolvers(
                            Placeholder.parsed("points", blocks + ""),
                            Placeholder.parsed("level", level.level() + ""),
                            Placeholder.parsed("next_points", nextXp + ""),
                            Placeholder.parsed("bar", levelManager.getProgressBar(blocks))
                    )
                    .build()
            ));
        }
    }
}
