package com.planetrealms.skyblock.player.pet.cmd;

import com.planetrealms.commandapi.arguments.EntitySelectorArgument;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.pet.egg.gui.PlayerPetEggSlotsGUI;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.entity.Player;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class PetHatchingCommand extends PaperUsageCommandTree {
    public PetHatchingCommand() {
        super("pethatching");

        this.withPermission("pr.command.pethatching")
                .then(new EntitySelectorArgument.OnePlayer("target")
                        .executes((sender, args) -> {
                            final Player target = args.getByClass(0, Player.class);
                            final PRPlayer player = INSTANCE.getPlayerManager().getFromCache(target.getUniqueId());
                            if (player == null) return;

                            new PlayerPetEggSlotsGUI(player, target).show(target);
                        })
                );
    }
}
