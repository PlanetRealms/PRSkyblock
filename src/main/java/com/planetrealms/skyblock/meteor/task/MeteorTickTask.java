package com.planetrealms.skyblock.meteor.task;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.meteor.Meteor;
import com.planetrealms.skyblock.meteor.MeteorManager;
import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class MeteorTickTask extends AbstractTask {

    private final MeteorManager meteorManager = INSTANCE.getMeteorManager();

    public MeteorTickTask() {
        super(INSTANCE);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .interval(1L)
                .timeUnit(CustomTimeUnit.SECONDS)
                .async(true)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        for (Meteor meteor : this.meteorManager.getValues()) {
            meteor.tick();
            if (meteor.getSecondsLeft() <= 0) {
                meteor.endEvent();
                Bukkit.broadcast(ColorUtils.color(
                        PRMessages.METEOR_EVENT_ENDED.get()
                ));

                this.meteorManager.remove(meteor.getMeteorId());
            }
        }
    }
}
