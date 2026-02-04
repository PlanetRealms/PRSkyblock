package gg.mylittleplanet.skyblock.player.pet.cmd;

import gg.mylittleplanet.IF.gui.type.util.Gui;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.pet.gui.PlayerPetSlotsGUI;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class PetCommand extends PaperUsageCommandTree {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    public PetCommand() {
        super("pet");

        this.executesPlayer((sender, args) -> {
            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                final MLPPlayer player = playerManager.getFromCache(sender.getUniqueId());
                final Gui gui = new PlayerPetSlotsGUI(player, sender);
                taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> gui.show(sender)));
            }));
        });
    }
}
