package gg.mylittleplanet.skyblock.planet.skills.gui;

import gg.mylittleplanet.toolkit.gui.button.GuiButton;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlanetPlayerPointsSkillSource;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlayerPointStats;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillSubtypeConfig;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.skyblock.planet.skills.level.PlanetSkillLevelManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetBaseSkillGUI extends ConfigChestGUI {
    private final OutlinePane outlinePane;
    private final PlanetSkillType skillType;
    private final PlanetPlayerPointsSkillSource<String, ?> skillSource;

    public PlanetBaseSkillGUI(@NotNull PlanetPoints points, @NotNull PlanetSkillType skillType) {
        super("planet_skills");
        this.skillType = skillType;
        this.outlinePane = new OutlinePane(9, 5);
        this.outlinePane.applyMask(this.mask);
        this.skillSource = (PlanetPlayerPointsSkillSource<String, ?>) points.getSource(skillType.getSourceType());
        this.initialize();
    }

    @Override
    protected void fill() {
        for (Map.Entry<String, PlanetSkillSubtypeConfig> entry : INSTANCE.getPlanetSkillManager().get(this.skillType).subtypeConfigs().entrySet()) {
            final PlayerPointStats stats = this.skillSource.getStatForKey(entry.getKey());

            final int blocks = stats.getCount();
            final double points = stats.getPoints();

            final PlanetSkillLevelManager levelManager = entry.getValue().levelManager();
            final PlanetSkillLevelManager.LevelInfo level = levelManager.getLevel(blocks);
            final int nextLevel = level.level() + 1;
            final int nextAmount = levelManager.getLastLevel() >= nextLevel
                    ? levelManager.get(nextLevel).amount()
                    : level.data().amount();

            this.outlinePane.addItem(new GuiButton(entry.getValue().item().clone()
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

        this.addPane(Slot.fromIndex(0), this.outlinePane);
    }
}
