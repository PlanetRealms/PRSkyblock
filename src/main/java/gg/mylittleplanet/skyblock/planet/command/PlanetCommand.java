package gg.mylittleplanet.skyblock.planet.command;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.command.arg.PlanetTemplateArgument;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetWarp;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class PlanetCommand extends CommandAPICommand {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    public PlanetCommand() {
        super("planet");

        this.withSubcommand(new CommandAPICommand("create")
                        .withArguments(new PlanetTemplateArgument())
                        .executesPlayer((sender, args) -> {
                            final String template = args.getUnchecked(0);
                            assert template != null;

                            final UUID playerId = sender.getUniqueId();

                            if (planetManager.has(playerId)) {
                                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_ALREADY_EXISTS.getValue()));
                                sounds.get("planet-already-exists").play(sender);
                                return;
                            }

                            final PlanetData planetData = new PlanetData(sender.getUniqueId(), template);
                            planetManager.createNewPlanetAsync(planetData).thenAccept(planet -> {
                                if (planet == null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_LOAD_ERROR.getValue()));
                                    sounds.get("planet-load-error").play(sender);
                                    return;
                                }
                                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_CREATION_SUCCESS.getValue()));
                                sounds.get("planet-creation-success").play(sender);

                                final MLPPlayer player = playerManager.get(sender.getUniqueId());
                                planet.joinPlayer(player);
                            });
                        })
                )
                .withSubcommand(new CommandAPICommand("home")
                        .withAliases("go")
                        .executesPlayer((sender, args) -> {
                            final UUID playerId = sender.getUniqueId();

                            planetManager.resolvePlanetAsync(playerId).thenAccept(planet -> {
                                if (planet == null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.getValue()));
                                    sounds.get("planet-not-created").play(sender);
                                    return;
                                }

                                final MLPPlayer player = playerManager.get(playerId);

                                planet.joinPlayer(player);
                            });
                        })
                )
                .withSubcommand(new CommandAPICommand("coop")
                        .executesPlayer((sender, args) -> {
                            final MLPPlayer player = playerManager.get(sender.getUniqueId());

                            if (player.getMemberPlanets().isEmpty()) {
                                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NO_COOP.getValue()));
                                sounds.get("planet-no-coop").play(sender);
                                return;
                            }

                            // only supports one coop planet for now
                            final PlanetData data = player.getMemberPlanets().getFirst();
                            final UUID planetId = data.getPlanetId();

                            planetManager.resolvePlanetAsync(planetId).thenAccept(planet -> {
                                if (planet == null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.getValue()));
                                    sounds.get("planet-not-created").play(sender);
                                    return;
                                }

                                planet.joinPlayer(player);
                            });
                        })
                )
                .withSubcommand(new CommandAPICommand("setwarp")
                        .executesPlayer((sender, args) -> {
                            final UUID playerId = sender.getUniqueId();

                            planetManager.resolvePlanetAsync(playerId).thenAccept(planet -> {
                                if (planet == null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.getValue()));
                                    sounds.get("planet-not-created").play(sender);
                                    return;
                                }

                                if (!sender.getWorld().equals(planet.getWorldInstance().getBukkitWorld())) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.NOT_ON_PLANET.getValue()));
                                }

                                planet.getPlanetData().setPlanetWarp(
                                        new PlanetWarp(
                                                sender.getLocation().clone()
                                        )
                                );
                                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_WARP_SET.getValue()));
                                sounds.get("planet-warp-set").play(sender);
                            });
                        })
                )
                .withSubcommand(new CommandAPICommand("delwarp")
                        .executesPlayer((sender, args) -> {
                            final UUID playerId = sender.getUniqueId();

                            planetManager.resolvePlanetAsync(playerId).thenAccept(planet -> {
                                if (planet == null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.getValue()));
                                    sounds.get("planet-not-created").play(sender);
                                    return;
                                }

                                planet.getPlanetData().setPlanetWarp(null);
                                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_WARP_DELETED.getValue()));
                                sounds.get("planet-warp-deleted").play(sender);
                            });
                        })
                );
    }
}
