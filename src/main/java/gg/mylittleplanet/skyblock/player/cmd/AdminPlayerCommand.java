package gg.mylittleplanet.skyblock.player.cmd;

import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commandapi.arguments.LongArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.economy.context.EconomyAction;
import gg.mylittleplanet.skyblock.economy.context.EconomyContext;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.command.arg.FormattedLongArgument;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class AdminPlayerCommand extends PaperUsageCommandTree {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    public AdminPlayerCommand() {
        super("adminplayer");

        final PaperUsageCommandTree tree = this.withPermission("mlp.admin.command.adminplayer");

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
                                        if (economyType.deposit(uuid, context, balanceToAdd))
                                            sender.sendMessage(ColorUtils.color("<green>Added " + balanceToAdd + " " + economyType.name().toLowerCase() + " to " + targetName + "!"));
                                        else
                                            ErrorLog.unexpectedError(
                                                    DebugSourceImpl.PLAYER_ECONOMY,
                                                    sender,
                                                    "An error has occurred while trying to set the balance."
                                            );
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
                                        if (economyType.withdraw(uuid, context, balanceToRemove))
                                            sender.sendMessage(ColorUtils.color("<green>Removed " + balanceToRemove + " " + economyType.name().toLowerCase() + " from " + targetName + "!"));
                                        else
                                            ErrorLog.unexpectedError(
                                                    DebugSourceImpl.PLAYER_ECONOMY,
                                                    sender,
                                                    "An error has occurred while trying to set the balance."
                                            );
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
                                            ErrorLog.unexpectedError(
                                                    DebugSourceImpl.PLAYER_ECONOMY,
                                                    sender,
                                                    "An error has occurred while trying to set the balance."
                                            );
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
