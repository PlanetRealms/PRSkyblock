package com.planetrealms.skyblock.player.pet.cmd;

import com.planetrealms.IF.gui.type.util.Gui;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.pet.gui.PlayerPetSlotsGUI;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class PetCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    public PetCommand() {
        super("pet");

        this.executesPlayer((sender, args) -> {
            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                final PRPlayer player = playerManager.getFromCache(sender.getUniqueId());
                final Gui gui = new PlayerPetSlotsGUI(player, sender);
                taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> gui.show(sender)));
            }));
        });
    }
}
