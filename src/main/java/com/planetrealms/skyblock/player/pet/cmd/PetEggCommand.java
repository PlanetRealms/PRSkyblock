package com.planetrealms.skyblock.player.pet.cmd;

import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.pet.egg.gui.PlayerPetEggSlotsGUI;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class PetEggCommand extends PaperUsageCommandTree {
    public PetEggCommand() {
        super("peteggs");
        this.executesPlayer((sender, args) -> {
            final PRPlayer player = INSTANCE.getPlayerManager().getFromCache(sender.getUniqueId());
            if (player != null)
                new PlayerPetEggSlotsGUI(player, sender).show(sender);
        });
    }
}
