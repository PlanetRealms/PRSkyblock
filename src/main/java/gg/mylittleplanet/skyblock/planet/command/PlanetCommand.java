package gg.mylittleplanet.skyblock.planet.command;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.command.arg.PlanetTemplateArgument;
import gg.mylittleplanet.skyblock.world.PlanetWorldManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;

@MLPCommand
public class PlanetCommand extends CommandAPICommand {
    private final PlanetWorldManager planetWorldManager = MLPSkyblock.INSTANCE.getPlanetWorldManager();

    public PlanetCommand() {
        super("planet");

        this.withSubcommand(new CommandAPICommand("create")
                        .withArguments(new PlanetTemplateArgument())
                        .executesPlayer((sender, args) -> {
                            final String template = args.getUnchecked(0);
                            assert template != null;

                            planetWorldManager.createPlanetWorld(sender.getUniqueId(), template).thenAccept(world -> {
                                if (world == null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_LOAD_ERROR.getValue()));
                                    return;
                                }
                                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_CREATION_SUCCESS.getValue()));
                            });
                        })
                )
                .withSubcommand(new CommandAPICommand("home")
                        .withAliases("go")
                        .executesPlayer((sender, args) -> {
                            planetWorldManager.getPlanetWorld(sender.getUniqueId()).thenAccept(world -> {
                                if (world == null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.getValue()));
                                    return;
                                }

                                sender.teleportAsync(world.getSpawnLocation());
                            });
                        })
                );
    }
}
