package com.planetrealms.skyblock.player.cmd;

import com.planetrealms.commandapi.arguments.GreedyStringArgument;
import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commandapi.arguments.LongArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.economy.context.EconomyAction;
import com.planetrealms.skyblock.economy.context.EconomyContext;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import com.planetrealms.skyblock.player.cmd.arg.PlayerVariableArgument;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.skyblock.player.variable.PlayerVariablesConfig;
import com.planetrealms.toolkit.command.arg.FormattedLongArgument;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class AdminPlayerCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    public AdminPlayerCommand() {
        super("adminplayer");

        final PaperUsageCommandTree tree = this.withPermission("pr.admin.command.adminplayer");

        for (PREconomyType economyType : PREconomyType.values()) { // register all economy commands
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

                                        economyType.deposit(uuid, context, balanceToAdd)
                                                .thenAccept(success -> {
                                                    if (!success) {
                                                        DEBUG_LOGGER.error(
                                                                DebugSourceImpl.PLAYER_ECONOMY,
                                                                sender,
                                                                "An error has occurred while trying to set the balance."
                                                        );
                                                        return;
                                                    }

                                                    sender.sendMessage(ColorUtils.color("<green>Added " + balanceToAdd + " " + economyType.name().toLowerCase() + " to " + targetName + "!"));
                                                });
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

                                        final EconomyContext context = new EconomyContext(EconomyAction.ADMIN_COMMAND);
                                        economyType.withdraw(uuid, context, balanceToRemove)
                                                .thenAccept(success -> {
                                                    if (!success) {
                                                        DEBUG_LOGGER.error(
                                                                DebugSourceImpl.PLAYER_ECONOMY,
                                                                sender,
                                                                "An error has occurred while trying to set the balance."
                                                        );
                                                        return;
                                                    }

                                                    sender.sendMessage(ColorUtils.color("<green>Removed " + balanceToRemove + " " + economyType.name().toLowerCase() + " from " + targetName + "!"));
                                                });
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
                                        economyType.setBalance(uuid, context, balanceToSet)
                                                .thenAccept(success -> {
                                                    if (!success) {
                                                        DEBUG_LOGGER.error(
                                                                DebugSourceImpl.PLAYER_ECONOMY,
                                                                sender,
                                                                "An error has occurred while trying to set the balance."
                                                        );
                                                        return;
                                                    }

                                                    sender.sendMessage(ColorUtils.color("<green>Set " + targetName + "'s " + economyType.name().toLowerCase() + " to " + balanceToSet + "!"));
                                                });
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

        this.thenNestedWithUsage(
                        new LiteralArgument("var"),
                        new LiteralArgument("set"),
                        new KnownPlayerNameArgument("player", false),
                        new PlayerVariableArgument(),
                        new GreedyStringArgument("value")
                                .executes((sender, args) -> {
                                    final String key = args.getUnchecked(1);

                                    final String value = args.getUnchecked(2);
                                    if (value == null || value.length() > 1024) {
                                        sender.sendMessage(ColorUtils.color("<red>Variable values must be at most 1024 characters."));
                                        return;
                                    }

                                    this.modifyVar(sender, args.getUnchecked(0), key, value);
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("var"),
                        new LiteralArgument("remove"),
                        new KnownPlayerNameArgument("player", false),
                        new PlayerVariableArgument()
                                .executes((sender, args) -> {
                                    final String key = args.getUnchecked(1);
                                    this.modifyVar(sender, args.getUnchecked(0), key, null);
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("var"),
                        new LiteralArgument("get"),
                        new KnownPlayerNameArgument("player", false),
                        new PlayerVariableArgument()
                                .executes((sender, args) -> {
                                    final String key = args.getUnchecked(1);
                                    assert key != null;

                                    final String playerName = args.getUnchecked(0);
                                    assert playerName != null;

                                    final UUID playerId = this.playerManager.getPlayerIdByName(playerName);
                                    if (playerId == null) {
                                        sender.sendMessage(ColorUtils.color("<red>Unknown player."));
                                        return;
                                    }

                                    INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, _ -> {
                                        final PRPlayer cached = this.playerManager.getFromCache(playerId);
                                        final RemotePlayerData remote = cached == null
                                                ? this.playerManager.getRemotePlayerData(playerId, true)
                                                : null;
                                        final String value = cached != null
                                                ? cached.getPlayerVariable(key)
                                                : remote == null ? PlayerVariablesConfig.getDefaultValue(key) : remote.getPlayerVariable(key);

                                        sender.sendMessage(ColorUtils.color(
                                                "<green><player>'s <key>: <white><value>",
                                                Placeholder.unparsed("player", playerName),
                                                Placeholder.unparsed("key", key),
                                                Placeholder.unparsed("value", value == null ? "" : value)
                                        ));
                                    }));
                                })
                );
    }

    private void modifyVar(CommandSender sender, String playerName, String key, String value) {
        final UUID playerId = this.playerManager.getPlayerIdByName(playerName);
        if (playerId == null) {
            sender.sendMessage(ColorUtils.color("<red>Unknown player."));
            return;
        }

        this.playerManager.modifyPlayerVariable(playerId, key, value)
                .thenAccept(success -> sender.sendMessage(ColorUtils.color(
                        success ? "<green>Player variable updated for <player>: <key>."
                                : "<red>Failed to update player variable for <player>: <key>.",
                        Placeholder.unparsed("player", playerName),
                        Placeholder.unparsed("key", key)
                )));
    }
}
