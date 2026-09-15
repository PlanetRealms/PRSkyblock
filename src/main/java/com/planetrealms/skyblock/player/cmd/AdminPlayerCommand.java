package com.planetrealms.skyblock.player.cmd;

import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commandapi.arguments.LongArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.economy.context.EconomyAction;
import com.planetrealms.skyblock.economy.context.EconomyContext;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import com.planetrealms.toolkit.command.arg.FormattedLongArgument;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;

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
    }
}
