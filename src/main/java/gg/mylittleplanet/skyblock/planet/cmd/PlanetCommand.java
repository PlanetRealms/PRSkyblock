package gg.mylittleplanet.skyblock.planet.cmd;

import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commandapi.arguments.MultiLiteralArgument;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.planet.cmd.arg.*;
import gg.mylittleplanet.skyblock.planet.cmd.sub.*;
import gg.mylittleplanet.skyblock.planet.cmd.sub.bank.PlanetBankCmdExecutor;
import gg.mylittleplanet.skyblock.planet.cmd.sub.bank.PlanetBankDepositCmdExecutor;
import gg.mylittleplanet.skyblock.planet.cmd.sub.bank.PlanetBankWithdrawCmdExecutor;
import gg.mylittleplanet.skyblock.planet.cmd.sub.tag.PlanetTagCmdExecutor;
import gg.mylittleplanet.skyblock.planet.cmd.sub.tag.PlanetTagRemoveCmdExecutor;
import gg.mylittleplanet.skyblock.planet.cmd.sub.visitor.*;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.toolkit.command.arg.FormattedLongArgument;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;

/**
 * Command for managing planets, including creating, joining, inviting, and leaving planets.
 * This command is registered with the CommandAPI and provides various subcommands for planet management.
 */
@MLPCommand
public class PlanetCommand extends PaperUsageCommandTree {

    public PlanetCommand() {
        super("planet");

        this.thenNestedWithUsage(
                        new LiteralArgument("create"),
                        new PlanetTemplateArgument()
                                .executesPlayer(new PlanetCreateCmdExecutor())
                )
                .then(new MultiLiteralArgument("home", "home", "go")
                        .executesPlayer(new PlanetHomeCmdExecutor())
                )
                .then(new LiteralArgument("sethome")
                        .executesPlayer(new PlanetSetHomeCmdExecutor())
                )
                .thenNestedWithUsage(
                        new MultiLiteralArgument("warp", "warp", "visit"),
                        new KnownPlayerNameArgument("player", false)
                                .executesPlayer(new PlanetWarpCmdExecutor())
                )
                .thenNestedWithUsage(
                        new LiteralArgument("invite"),
                        new KnownPlayerNameArgument("player", true)
                                .executesPlayer(new PlanetInviteCmdExecutor())
                )
                .thenNestedWithUsage(
                        new LiteralArgument("invitelist")
                                .executesPlayer(new PlanetInviteListCmdExecutor())
                )
                .thenNestedWithUsage(
                        new LiteralArgument("deinvite"),
                        new PlanetSentInviteArgument()
                                .executesPlayer(new PlanetDeInviteCmdExecutor())
                )
                .thenNestedWithUsage(
                        new LiteralArgument("join"),
                        new PlanetReceivedInviteArgument()
                                .executesPlayer(new PlanetJoinCmdExecutor())
                )
                .then(new LiteralArgument("leave")
                        .executesPlayer(new PlanetLeaveCmdExecutor())
                )
                .thenNestedWithUsage(
                        new LiteralArgument("kick"),
                        new PlanetMemberArgument(true)
                                .executesPlayer(new PlanetKickCmdExecutor())
                )
                .then(new MultiLiteralArgument("bin", "bin", "collect")
                        .executesPlayer(new PlanetBinCmdExecutor())
                )
                .then(new LiteralArgument("settings")
                        .executesPlayer(new PlanetSettingsCmdExecutor())
                )
                .then(new LiteralArgument("members")
                        .executesPlayer(new PlanetMembersCmdExecutor())
                )
                .then(new LiteralArgument("bank")
                        .executesPlayer(new PlanetBankCmdExecutor())
                )
                .thenNestedWithUsage(
                        new LiteralArgument("bank"),
                        new LiteralArgument("withdraw"),
                        new FormattedLongArgument("amount")
                                .executesPlayer(new PlanetBankWithdrawCmdExecutor())
                )
                .thenNestedWithUsage(
                        new LiteralArgument("bank"),
                        new LiteralArgument("deposit"),
                        new FormattedLongArgument("amount")
                                .executesPlayer(new PlanetBankDepositCmdExecutor())
                )
                .then(new LiteralArgument("upgrades")
                        .executesPlayer(new PlanetUpgradeCmdExecutor())
                )
                .then(new LiteralArgument("skills")
                        .executesPlayer(new PlanetSkillsCmdExecutor())
                )
                .then(new LiteralArgument("top")
                        .executesPlayer(new PlanetTopCmdExecutor())
                )
                .then(new LiteralArgument("history")
                        .executesPlayer(new PlanetHistoryCmdExecutor())
                )
                .then(new LiteralArgument("points")
                        .executesPlayer(new PlanetPointsCmdExecutor())
                )
                .then(new MultiLiteralArgument("ad", "ad", "bid", "advertisement")
                        .executesPlayer(new PlanetAdCmdExecutor())
                )
                .then(new LiteralArgument("tag")
                        .executesPlayer(new PlanetTagCmdExecutor())
                )
                .thenNestedWithUsage(
                        new LiteralArgument("tag"),
                        new LiteralArgument("remove")
                                .executesPlayer(new PlanetTagRemoveCmdExecutor())
                )
                .then(new LiteralArgument("chat")
                        .executesPlayer(new PlanetChatCmdExecutor())
                )
                .thenNestedWithUsage(
                        new LiteralArgument("visitor"),
                        new LiteralArgument("invite"),
                        new KnownPlayerNameArgument("player", true)
                                .executesPlayer(new PlanetVisitorInviteCmdExecutor())
                )
                .thenNestedWithUsage(
                        new LiteralArgument("visitor"),
                        new LiteralArgument("kick"),
                        new PlanetVisitorArgument()
                                .executesPlayer(new PlanetVisitorKickCmdExecutor())
                )
                .thenNestedWithUsage(
                        new LiteralArgument("visitor"),
                        new LiteralArgument("kickall")
                                .executesPlayer(new PlanetVisitorKickAllCmdExecutor())
                )
                .thenNestedWithUsage(
                        new LiteralArgument("visitor"),
                        new LiteralArgument("ban"),
                        new KnownPlayerNameArgument("player", true)
                                .executesPlayer(new PlanetVisitorBanCmdExecutor())
                )
                .thenNestedWithUsage(
                        new LiteralArgument("visitor"),
                        new LiteralArgument("unban"),
                        new PlanetBannedVisitorArgument()
                                .executesPlayer(new PlanetVisitorUnBanCmdExecutor())
                )
                .thenNestedWithUsage(
                        new LiteralArgument("playerlist")
                                .executesPlayer(new PlanetPlayerListCmdExecutor())
                )
                .then(new LiteralArgument("boosters")
                        .executesPlayer(new PlanetBoostersCmdExecutor())
                );
    }
}
