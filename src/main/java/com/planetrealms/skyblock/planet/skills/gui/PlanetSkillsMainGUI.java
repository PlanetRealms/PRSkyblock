package com.planetrealms.skyblock.planet.skills.gui;

import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.planet.remote.points.RemotePlanetPoints;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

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
        final RemotePlanetPoints points = this.planetData.getPoints();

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
