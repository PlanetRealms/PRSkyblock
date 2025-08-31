package gg.mylittleplanet.skyblock.planet.generators.tasks;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.generators.PlanetOreGenerator;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.jetbrains.annotations.NotNull;

public class PlanetOreGeneratorTask extends AbstractTask {

    private final PlanetManager planetManager = MLPSkyblock.INSTANCE.getPlanetManager();

    public PlanetOreGeneratorTask() {
        super(MLPSkyblock.INSTANCE);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .timeUnit(CustomTimeUnit.SECONDS)
                .interval(1L)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        this.planetManager.getValues().forEach(planetInstance ->
                planetInstance.getPlanetData().getOreGenerators().forEach(PlanetOreGenerator::update));
    }
}
