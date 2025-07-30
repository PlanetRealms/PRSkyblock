package gg.mylittleplanet.skyblock;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.player.MLPPlayer;

@MLPCommand
public class TestCommand extends CommandAPICommand {

    public TestCommand() {
        super("test");

        this.executesPlayer((sender, args) -> {
            final MLPPlayer player = MLPSkyblock.INSTANCE.getPlayerManager().get(sender.getUniqueId());
            final PlanetInstance planetInstance = MLPSkyblock.INSTANCE.getPlanetManager().get(sender.getUniqueId());

            planetInstance.upgradeIslandSize(player).thenAccept(result -> System.out.println("Upgrade result: " + result));
        });
    }
}
