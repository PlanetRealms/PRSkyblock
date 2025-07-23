package gg.mylittleplanet.skyblock.player.cmd;

import com.infernalsuite.asp.api.exceptions.UnknownWorldException;
import com.infernalsuite.asp.loaders.mongo.MongoLoader;
import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.IntegerArgument;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class AdminPlayerCommand extends CommandAPICommand {
    private final MongoLoader slimeLoader = INSTANCE.getSlimeLoader();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    public AdminPlayerCommand() {
        super("adminplayer");

        this.withPermission("mlp.admin.command.player")
                .withSubcommand(new CommandAPICommand("purge")
                        .withArguments(new KnownPlayerNameArgument("player"))
                        .executes((sender, args) -> {
                            final String playerName = args.getUnchecked(0);
                            assert playerName != null;
                            final UUID playerId = playerManager.getPlayerIdByName(playerName);
                            if (playerId == null) {
                                sender.sendMessage(ColorUtils.color("<red>Player not found in the database!"));
                                return;
                            }

                            final Player bukkitPlayer = Bukkit.getPlayer(playerId);
                            if (bukkitPlayer != null)
                                // kick the player to make sure no additional data is saved or used
                                bukkitPlayer.kick(ColorUtils.color("<red>Your planet data has been purged! Please rejoin to create a new planet."));

                            try {
                                slimeLoader.deleteWorld(playerId.toString());
                            } catch (IOException | UnknownWorldException e) {
                                sender.sendMessage(ColorUtils.color("<red>Failed to purge planet world from the database!"));
                            }

                            playerManager.remove(playerId);
                            planetManager.remove(playerId);
                            planetDataManager.remove(playerId);

                            // FIXME need to remove him as a member from all planets

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                playerManager.saveAction();
                                planetDataManager.saveAction();
                            }));

                            sender.sendMessage(ColorUtils.color("<green>Successfully purged planet world and data and player data for " + playerId + "!"));
                        })
                )
                .withSubcommand(new CommandAPICommand("stars")
                        .withSubcommand(new CommandAPICommand("add")
                                .withArguments(new KnownPlayerNameArgument("player"))
                                .withArguments(new IntegerArgument("stars"))
                                .executes((sender, args) -> {
                                })
                        )
                        .withSubcommand(new CommandAPICommand("remove")
                                .withArguments(new KnownPlayerNameArgument("player"))
                                .withArguments(new IntegerArgument("stars"))
                                .executes((sender, args) -> {
                                })
                        )
                        .withSubcommand(new CommandAPICommand("set")
                                .withArguments(new KnownPlayerNameArgument("player"))
                                .withArguments(new IntegerArgument("stars"))
                                .executes((sender, args) -> {

                                })
                        )
                );
    }
}
