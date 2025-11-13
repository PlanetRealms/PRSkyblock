package gg.mylittleplanet.skyblock.player.cmd;

import com.infernalsuite.asp.api.exceptions.UnknownWorldException;
import com.infernalsuite.asp.loaders.mongo.MongoLoader;
import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commandapi.arguments.LongArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.economy.context.EconomyAction;
import gg.mylittleplanet.skyblock.economy.context.EconomyContext;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.world.PlanetWorldManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.command.arg.FormattedLongArgument;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import gg.mylittleplanet.toolkit.messaging_channel.PluginMessagingChannel;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.removePlayerFromPlanetData;

@MLPCommand
public class AdminPlayerCommand extends UsageCommandTree {
    private final MongoLoader slimeLoader = INSTANCE.getSlimeLoader();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PluginMessagingChannel pluginMessagingChannel = INSTANCE.getPluginMessagingChannel();
    private final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();

    public AdminPlayerCommand() {
        super("adminplayer");

        final UsageCommandTree tree = this.withPermission("mlp.admin.command.adminplayer")
                .thenNestedWithUsage(
                        // FIXME delete player data file on his quit
                        new LiteralArgument("purge"),
                        new KnownPlayerNameArgument("player", false)
                                .executes((sender, args) -> {
                                    final String targetName = args.getUnchecked(0);
                                    assert targetName != null;

                                    taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                        final UUID targetId = playerManager.getPlayerIdByName(targetName);
                                        if (targetId == null) {
                                            sender.sendMessage(ColorUtils.color("<red>Player not found in the database!"));
                                            return;
                                        }

                                        final Set<UUID> planetMembers = planetManager.getPlanetMembers(targetId, false);
                                        final List<UUID> toKick = new ArrayList<>();
                                        if (planetMembers != null)
                                            toKick.addAll(planetMembers);
                                        toKick.add(targetId);

                                        if (!this.hasEnoughPlayersToProxyKick(toKick)) {
                                            sender.sendMessage(ColorUtils.color(
                                                    "<red>Not enough players online to proxy kick the target player and all planet members!"
                                            ));
                                            return;
                                        }

                                        final List<UUID> kicked = new ArrayList<>();
                                        if (!this.playerKicked(sender, targetId, targetName, kicked)) return;
                                        kicked.add(targetId);

                                        if (planetMembers != null) {
                                            planetMembers.forEach(memberId -> {
                                                final String memberName = playerManager.getPlayerNameByIdSafe(memberId);
                                                if (this.playerKicked(sender, memberId, memberName, kicked))
                                                    kicked.add(memberId);
                                            });
                                        }

                                        taskScheduler.schedule(Tasks.laterAsync(INSTANCE, 20, ctx2 -> {
                                            final MLPPlayer mlpPlayer = playerManager.get(targetId, false);

                                            final UUID planetId = mlpPlayer.getMemberPlanet();
                                            if (planetId != null) {
                                                final String remotePlanetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                                // is on different server
                                                if (remotePlanetServer != null)
                                                    remotePlanetManager.kickRemotePlanetPlayer(targetId, remotePlanetServer, planetId, targetId);
                                                else {
                                                    // is either here or is not loaded anywhere so we can load it here
                                                    final PlanetData planetData = planetDataManager.get(planetId, false);
                                                    if (planetData != null)
                                                        removePlayerFromPlanetData(
                                                                targetId,
                                                                planetData
                                                        );
                                                }
                                            }

                                            mlpPlayer.getHomes().clear();

                                            // FIXME should also kick all player on the planet world on
                                            // FIXME and should properly shutdown the planet first maybe?

                                            playerManager.remove(targetId);
                                            final PlanetInstance instance = planetManager.getAndRemove(targetId);
                                            if (instance != null) {
                                                instance.shutdown();
                                                this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx3 -> Bukkit.unloadWorld(instance.getWorldInstance().getName(), false)));
                                            }

                                            planetDataManager.remove(targetId);
                                            planetInvitesManager.getInvitesForSender(targetId).forEach(invite ->
                                                    planetInvitesManager.removeValue(invite.getPlanetId(), invite)
                                            );
                                            planetInvitesManager.getInvitesForRecipient(targetId).forEach(invite ->
                                                    planetInvitesManager.removeValue(invite.getPlanetId(), invite)
                                            );

                                            playerManager.saveAction();
                                            planetDataManager.saveAction();
                                            planetInvitesManager.saveAction();

                                            try {
                                                slimeLoader.deleteWorld(PlanetWorldManager.WORLD_PREFIX + targetId);
                                            } catch (IOException | UnknownWorldException e) {
                                                sender.sendMessage(ColorUtils.color("<red>Failed to purge planet world from the database!"));
                                                e.printStackTrace();
                                            }

                                            sender.sendMessage(ColorUtils.color("<green>Successfully purged planet world and data and player data for " + targetName + "(" + targetId + ") !"));
                                        }));
                                    }));
                                })
                );

        for (MLPEconomyType economyType : MLPEconomyType.values()) { // register all economy commands
            tree.thenNestedWithUsage(
                            new LiteralArgument(economyType.name().toLowerCase()),
                            new LiteralArgument("add"),
                            new KnownPlayerNameArgument("player", false),
                            new LongArgument("amount")
                                    .executes((sender, args) -> {
                                        final String targetName = args.getUnchecked(0);
                                        final long balanceToAdd = args.getUnchecked(1);
                                        assert targetName != null;

                                        final UUID uuid = playerManager.getPlayerIdByName(targetName);
                                        if (uuid == null) {
                                            sender.sendMessage(ColorUtils.color("<red>Player not found in the database!"));
                                            return;
                                        }

                                        final EconomyContext context = new EconomyContext(EconomyAction.ADMIN_COMMAND);
                                        if (economyType.setBalance(uuid, context, economyType.getBalance(uuid) + balanceToAdd))
                                            sender.sendMessage(ColorUtils.color("<green>Added " + balanceToAdd + " " + economyType.name().toLowerCase() + " to " + targetName + "!"));
                                        else
                                            ErrorLog.unexpectedError(sender, "An error has occurred while trying to set the balance.");
                                    })
                    )
                    .thenNestedWithUsage(
                            new LiteralArgument(economyType.name().toLowerCase()),
                            new LiteralArgument("remove"),
                            new KnownPlayerNameArgument("player", false),
                            new LongArgument("amount")
                                    .executes((sender, args) -> {
                                        final String targetName = args.getUnchecked(0);
                                        final long balanceToRemove = args.getUnchecked(1);
                                        assert targetName != null;

                                        final UUID uuid = playerManager.getPlayerIdByName(targetName);
                                        if (uuid == null) {
                                            sender.sendMessage(ColorUtils.color("<red>Player not found in the database!"));
                                            return;
                                        }

                                        final long balanceToSet = Math.max(0, economyType.getBalance(uuid) - balanceToRemove);
                                        final EconomyContext context = new EconomyContext(EconomyAction.ADMIN_COMMAND);
                                        if (economyType.setBalance(uuid, context, balanceToSet))
                                            sender.sendMessage(ColorUtils.color("<green>Removed " + balanceToRemove + " " + economyType.name().toLowerCase() + " from " + targetName + "!"));
                                        else
                                            ErrorLog.unexpectedError(sender, "An error has occurred while trying to set the balance.");
                                    })
                    )
                    .thenNestedWithUsage(
                            new LiteralArgument(economyType.name().toLowerCase()),
                            new LiteralArgument("set"),
                            new KnownPlayerNameArgument("player", false),
                            new FormattedLongArgument("amount")
                                    .executes((sender, args) -> {
                                        final String targetName = args.getUnchecked(0);
                                        final long balanceToSet = args.getUnchecked(1);
                                        assert targetName != null;

                                        final UUID uuid = playerManager.getPlayerIdByName(targetName);
                                        if (uuid == null) {
                                            sender.sendMessage(ColorUtils.color("<red>Player not found in the database!"));
                                            return;
                                        }

                                        final EconomyContext context = new EconomyContext(EconomyAction.ADMIN_COMMAND);
                                        if (economyType.setBalance(uuid, context, balanceToSet))
                                            sender.sendMessage(ColorUtils.color("<green>Set " + targetName + "'s " + economyType.name().toLowerCase() + " to " + balanceToSet + "!"));
                                        else
                                            ErrorLog.unexpectedError(sender, "An error has occurred while trying to set the balance.");
                                    })
                    )
                    .thenNestedWithUsage(
                            new LiteralArgument(economyType.name().toLowerCase()),
                            new LiteralArgument("get"),
                            new KnownPlayerNameArgument("player", false)
                                    .executes((sender, args) -> {
                                        final String targetName = args.getUnchecked(0);
                                        assert targetName != null;

                                        final UUID uuid = playerManager.getPlayerIdByName(targetName);
                                        if (uuid == null) {
                                            sender.sendMessage(ColorUtils.color("<red>Player not found in the database!"));
                                            return;
                                        }

                                        sender.sendMessage(ColorUtils.color("<green>" + targetName + " has " + economyType.getBalance(uuid) + " " + economyType.name().toLowerCase() + "."));
                                    })
                    );
        }
    }

    public boolean playerKicked(CommandSender sender, UUID targetId, String targetName, List<UUID> alreadyKicked) {
        if (!playerManager.isOnline(targetId)) {
            System.out.println("TARGET OFFLINE = " + targetName + " using " + sender.getName());
            return true;
        }

        final Player proxy = Bukkit.getOnlinePlayers().stream()
                .filter(p -> !alreadyKicked.contains(p.getUniqueId()))
                .findFirst()
                .orElse(null);

        if (proxy == null) {
            sender.sendMessage(ColorUtils.color(
                    "<red>Need at least one other player online on this server (not already used) to send the data purge request!"
            ));
            System.out.println("NO AVAILABLE PLAYER TO KICK = " + targetName + " using " + sender.getName());
            return false;
        }

        System.out.println("MESSAGE KICK PLAYER = " + targetName + " using " + proxy.getName());
        pluginMessagingChannel.kickPlayer(
                proxy,
                targetName,
                ColorUtils.color("<red>Your data has been purged")
        );
        return true;
    }

    public boolean hasEnoughPlayersToProxyKick(List<UUID> toKick) {
        return Bukkit.getOnlinePlayers().stream()
                .anyMatch(p -> !toKick.contains(p.getUniqueId()));
    }
}
