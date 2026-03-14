package gg.mylittleplanet.skyblock.planet.skills.gui;

import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetSkillsMainGUI extends ConfigChestGUI {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final StaticPane staticPane;
    private final @NotNull RemotePlanetData planetData;

    public PlanetSkillsMainGUI(@NotNull RemotePlanetData planetData) {
        super("planet_skills_main");
        this.staticPane = new StaticPane(9, this.getRows());
        this.planetData = planetData;
        this.initialize();
    }


    @Override
    protected void fill() {
        final PlanetPoints points = this.planetData.getPoints();

        for (PlanetSkillType skillType : PlanetSkillType.values()) {
            this.setButton(
                    this.staticPane,
                    skillType.name().toLowerCase(),
                    new TagResolver[] {
                            Placeholder.parsed("points", points.getSource(skillType.getSourceType()).getTotalPoints() + "")
                    },
                    event ->
                            this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                                    new PlanetBaseSkillGUI(points, skillType).show(event.getWhoClicked())
                            ))
            );
        }

        this.addPane(Slot.fromIndex(0), this.staticPane);
    }
}
