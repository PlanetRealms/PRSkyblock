package gg.mylittleplanet.skyblock;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.pet.config.PetConfig;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken.BlocksBrokenContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import org.bukkit.Material;

@MLPCommand
public class TestCommand extends CommandAPICommand {

    public TestCommand() {
        super("test");

        this.executesPlayer((sender, args) -> {
            final MLPPlayer player = MLPSkyblock.INSTANCE.getPlayerManager().getFromCache(sender.getUniqueId());
            final PlanetInstance planetInstance = MLPSkyblock.INSTANCE.getPlanetManager().get(sender.getUniqueId());
           
            //MLPSkyblock.INSTANCE.getGlobalSeasonManager().endCurrentSeason();

//            new PlanetMemberSettingsGUI(
//                    planetInstance.getPlanetData(),
//                    Bukkit.getPlayerUniqueId("test2"),
//                    planetInstance.getPlanetData().getMembers().get(Bukkit.getPlayerUniqueId("test2"))
//            ).show(sender);

//            new PlanetSettingsGUI(planetInstance).show(sender);

//            planetInstance.getPlanetData().addPoints(PlanetPointsSourceType.BLOCKS_BROKEN, new BlocksBrokenContext(100, 1, player, Material.DIRT));
//            System.out.println("POINTS TOTAL = " + planetInstance.getPlanetData().getPoints().getTotalPoints());
//            System.out.println("POINTS SOURCE = " + planetInstance.getPlanetData().getPoints().getSource(PlanetPointsSourceType.BLOCKS_BROKEN));
            //planetInstance.upgradeIslandSize(player).thenAccept(result -> System.out.println("Upgrade result: " + result));

           // MLPSkyblock.INSTANCE.getGlobalSeasonManager().endCurrentSeason();

            final PlayerPetInstance petInstance = PlayerPetInstance.newInstance(player);
            //sender.getInventory().addItem(PetConfig.PET_EGG_ITEM.getItemStack());
        });
    }
}
