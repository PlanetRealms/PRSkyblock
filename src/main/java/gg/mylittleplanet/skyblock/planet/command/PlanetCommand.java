package gg.mylittleplanet.skyblock.planet.command;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.command.arg.PlanetTemplateArgument;
import gg.mylittleplanet.skyblock.world.PlanetWorldManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class PlanetCommand extends CommandAPICommand {
    // FIXME planet manager should be used here instead
    private final PlanetWorldManager planetWorldManager = INSTANCE.getPlanetWorldManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    public PlanetCommand() {
        super("planet");

        this.withSubcommand(new CommandAPICommand("create")
                        .withArguments(new PlanetTemplateArgument())
                        .executesPlayer((sender, args) -> {
                            final String template = args.getUnchecked(0);
                            assert template != null;

                            planetWorldManager.createPlanetWorldAsync(sender.getUniqueId(), template).thenAccept(world -> {
                                if (world == null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_LOAD_ERROR.getValue()));
                                    sounds.get("planet-load-error").play(sender);
                                    return;
                                }
                                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_CREATION_SUCCESS.getValue()));
                                sounds.get("planet-creation-success").play(sender);
                            });
                        })
                )
                .withSubcommand(new CommandAPICommand("home")
                        .withAliases("go")
                        .executesPlayer((sender, args) -> {
                            planetWorldManager.getPlanetWorldAsync(sender.getUniqueId()).thenAccept(world -> {
                                if (world == null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.getValue()));
                                    sounds.get("planet-not-created").play(sender);
                                    return;
                                }

                                // FIXME should TP to the player's last location
                                sender.teleportAsync(world.getBukkitWorld().getSpawnLocation());
                                sounds.get("planet-home");
                            });
                        })
                )
                .withSubcommand(new CommandAPICommand("coop")
                        .executesPlayer((sender, args) -> {
                            // FIXME finish this. Should take the first member planet from the player data class and tp him to it
                        })
                );
    }
}
