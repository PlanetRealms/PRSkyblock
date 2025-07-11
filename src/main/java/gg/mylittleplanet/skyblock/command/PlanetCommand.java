package gg.mylittleplanet.skyblock.command;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;

@MLPCommand
public class PlanetCommand extends CommandAPICommand {

    public PlanetCommand() {
        super("planet");

        this.executesPlayer((sender, args) -> {
            MLPSkyblock.INSTANCE.getPlanetWorldManager().getPlayerPlanetWorld(sender.getUniqueId()).thenAccept(world -> {
                sender.teleportAsync(world.getSpawnLocation());
            });
        });
    }
}
