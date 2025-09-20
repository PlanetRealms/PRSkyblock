package gg.mylittleplanet.skyblock.planet.skills.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.PatternPane;
import gg.mylittleplanet.IF.pane.util.Pattern;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillManager;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.skyblock.planet.skills.gui.impl.PlanetFarmingSkillGUI;
import gg.mylittleplanet.skyblock.planet.skills.gui.impl.PlanetMiningSkillGUI;
import gg.mylittleplanet.skyblock.planet.skills.gui.impl.PlanetSlayingSkillGUI;
import gg.mylittleplanet.toolkit.builder.ItemBuilder;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

public class PlanetSkillsGUI extends ChestGui {

    private final TaskScheduler taskScheduler = MLPSkyblock.INSTANCE.getTaskScheduler();
    private final Pattern pattern = new Pattern(
            "111111111",
            "100000001",
            "102345601",
            "100000001",
            "111111111"
    );
    private final PatternPane patternPane = new PatternPane(0, 0, 9, 5, this.pattern);

    private final @NotNull RemotePlanetData planetData;

    public PlanetSkillsGUI(@NotNull RemotePlanetData planetData) {
        super(5, ComponentHolder.of(ColorUtils.color("Skills")));
        this.planetData = planetData;
        this.initialize();
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        this.patternPane.bindItem(
                '1',
                new GuiItem(new ItemBuilder(Material.BLACK_STAINED_GLASS_PANE)
                        .displayName(Component.empty())
                        .build()
                )
        );

        final PlanetPoints points = this.planetData.getPoints();
        final PlanetSkillManager skillManager = MLPSkyblock.INSTANCE.getPlanetSkillManager();
        this.patternPane.bindItem(
                '2',
                new GuiItem(skillManager.get(PlanetSkillType.SLAYING)
                        .item()
                        .clone()
                        .setTagResolvers(
                                Placeholder.parsed("points", points.getSource(PlanetPointsSourceType.ENTITY_KILLS) + "")
                        )
                        .build(),
                        event -> this.taskScheduler.schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx ->
                                new PlanetSlayingSkillGUI(points).show(event.getWhoClicked())
                        ))
                )
        );
        this.patternPane.bindItem(
                '3',
                new GuiItem(skillManager.get(PlanetSkillType.MINING)
                        .item()
                        .clone()
                        .setTagResolvers(
                                Placeholder.parsed("points", points.getSource(PlanetPointsSourceType.BLOCKS_BROKEN) + "")
                        )
                        .build(),
                        event -> this.taskScheduler.schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx ->
                                new PlanetMiningSkillGUI(points).show(event.getWhoClicked())
                        ))
                )
        );
        this.patternPane.bindItem(
                '4',
                new GuiItem(skillManager.get(PlanetSkillType.FARMING)
                        .item()
                        .clone()
                        .setTagResolvers(
                                Placeholder.parsed("points", points.getSource(PlanetPointsSourceType.CROPS_FARMED) + "")
                        )
                        .build(),
                        event ->
                                this.taskScheduler.schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx ->
                                        new PlanetFarmingSkillGUI(points).show(event.getWhoClicked())
                                ))
                )
        );


        this.addPane(this.patternPane);
    }
}
