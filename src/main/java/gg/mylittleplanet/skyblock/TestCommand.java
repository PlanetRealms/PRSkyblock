package gg.mylittleplanet.skyblock;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.MLPPlayer;

@MLPCommand
public class TestCommand extends CommandAPICommand {

    public TestCommand() {
        super("test");

        this.executesPlayer((sender, args) -> {
                    final MLPPlayer player = MLPSkyblock.INSTANCE.getPlayerManager().get(sender.getUniqueId());
                    // final PlanetInstance planetInstance = MLPSkyblock.INSTANCE.getPlanetManager().get(sender.getUniqueId());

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

                    final PlayerPetInstance petInstance = PlayerPetInstance.newInstance(player);
                })
                .withSubcommand(new CommandAPICommand("test2")
                        .executesPlayer((sender, args) -> {
                            System.out.println("CUSTOM ANIM PLAY BEFORE = " + PlayerPetInstance.TEST.getActiveModel().getAnimationHandler().getAnimations());
                            PlayerPetInstance.TEST.getActiveModel().getAnimationHandler().playAnimation("walking", 0, 0, 1, true);
                            System.out.println("AFTER = " + PlayerPetInstance.TEST.getActiveModel().getAnimationHandler().getAnimations());
                        })
                );
    }
}
