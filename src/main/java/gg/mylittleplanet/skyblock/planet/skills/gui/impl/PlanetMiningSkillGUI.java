package gg.mylittleplanet.skyblock.planet.skills.gui.impl;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken.BlocksBrokenSource;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlayerPointStats;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillSubtypeConfig;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.skyblock.planet.skills.gui.PlanetBaseSkillGUI;
import gg.mylittleplanet.skyblock.planet.skills.level.PlanetSkillLevelManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

// FIXME every skill gui is basically the same. Merge the logics
public class PlanetMiningSkillGUI extends PlanetBaseSkillGUI {
    private final @NotNull BlocksBrokenSource source;

    public PlanetMiningSkillGUI(@NotNull PlanetPoints points) {
        super("Mining Skill");
        this.source = (BlocksBrokenSource) points.getSource(PlanetPointsSourceType.BLOCKS_BROKEN);
    }

    @Override
    protected void fill() {
        for (Map.Entry<String, PlanetSkillSubtypeConfig> entry : MLPSkyblock.INSTANCE.getPlanetSkillManager().get(PlanetSkillType.MINING).subtypeConfigs().entrySet()) {
            final PlayerPointStats stats = this.source.getStatForKey(entry.getKey());

            final int blocks = stats.getCount();
            final double points = stats.getPoints();

            final PlanetSkillLevelManager levelManager = entry.getValue().levelManager();
            final PlanetSkillLevelManager.LevelInfo level = levelManager.getLevel(blocks);
            final int nextLevel = level.level() + 1;
            final int nextAmount = levelManager.getLastLevel() >= nextLevel
                    ? levelManager.get(nextLevel).amount()
                    : level.data().amount();

            this.outlinePane.addItem(new GuiItem(entry.getValue().item().clone()
                    .setTagResolvers(
                            Placeholder.parsed("count", blocks + ""),
                            Placeholder.parsed("points", (int)points + ""),
                            Placeholder.parsed("level", level.level() + ""),
                            Placeholder.parsed("next_amount", nextAmount + ""),
                            Placeholder.parsed("bar", levelManager.getProgressBar(blocks))
                    )
                    .build()
            ));
        }
    }
}
