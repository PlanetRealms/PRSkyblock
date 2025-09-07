package gg.mylittleplanet.skyblock.player.pet.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetFactory;
import gg.mylittleplanet.skyblock.player.pet.gui.PlayerPetSlotsGUI;

@MLPCommand
public class PetCommand extends CommandAPICommand {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    public PetCommand() {
        super("pet");

        this.executesPlayer((sender, args) -> {
            final MLPPlayer player = playerManager.getFromCache(sender.getUniqueId());
            new PlayerPetSlotsGUI(player, sender).show(sender);
            sender.getInventory().addItem(PlayerPetFactory.getRandomPet().getTypeConfig().getItemStack());
        });
    }
}
