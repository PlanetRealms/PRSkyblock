package com.planetrealms.skyblock.planet.skills.gui;

import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.IF.pane.OutlinePane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.planet.points.PlanetPoints;
import com.planetrealms.skyblock.planet.points.source.player.PlanetPlayerPointsSkillSource;
import com.planetrealms.skyblock.planet.points.source.player.PlayerPointStats;
import com.planetrealms.skyblock.planet.skills.PlanetSkillSubtypeConfig;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import com.planetrealms.skyblock.planet.skills.level.PlanetSkillLevelManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlanetBaseSkillGUI extends ConfigChestGUI {
    private final OutlinePane outlinePane;
    private final PlanetSkillType skillType;
    private final PlanetPlayerPointsSkillSource<String, ?> skillSource;

    public PlanetBaseSkillGUI(@NotNull PlanetPoints points, @NotNull PlanetSkillType skillType) {
        super("planet_skills");
        this.skillType = skillType;
        this.outlinePane = new OutlinePane(9, this.getRows());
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

            this.outlinePane.addItem(GuiButton.of(entry.getValue().item().clone()
                    .setTagResolvers(
                            Placeholder.parsed("count", blocks + ""),
                            Placeholder.parsed("points", (int)points + ""),
                            Placeholder.parsed("level", level.level() + ""),
                            Placeholder.parsed("next_amount", nextAmount + ""),
                            Placeholder.parsed("bar", levelManager.getProgressBar(blocks))
                    )
                    .builder()
            ));
        }

        this.addPane(Slot.fromIndex(0), this.outlinePane);
    }
}
