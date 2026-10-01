package com.planetrealms.skyblock.planet.ore_generator.task;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.ore_generator.PlanetOreGeneratorInstance;
import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

public class PlanetOreGeneratorTask extends AbstractTask {
    private final PlanetManager planetManager = PRSkyblock.INSTANCE.getPlanetManager();

    public PlanetOreGeneratorTask(@NotNull JavaPlugin plugin) {
        super(plugin);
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
        // Performance optimization: Replace Stream pipeline with direct enhanced-for loops
        // to prevent Stream/Spliterator/lambda object allocations on every 1-second tick interval.
        for (PlanetInstance planetInstance : this.planetManager.getValues()) {
            for (PlanetOreGeneratorInstance generator : planetInstance.getActiveOreGenerators()) {
                generator.update();
            }
        }
    }
}
