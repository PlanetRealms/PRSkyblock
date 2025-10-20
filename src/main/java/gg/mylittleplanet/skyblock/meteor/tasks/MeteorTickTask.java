package gg.mylittleplanet.skyblock.meteor.tasks;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.meteor.Meteor;
import gg.mylittleplanet.skyblock.meteor.MeteorManager;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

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
                meteor.rollback();
                Bukkit.broadcast(ColorUtils.color(
                        MLPMessages.METEOR_EVENT_ENDED.get()
                ));

                this.meteorManager.remove(meteor.getMeteorId());
            }
        }
    }
}
