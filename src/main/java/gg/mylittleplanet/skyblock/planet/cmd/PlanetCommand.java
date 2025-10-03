package gg.mylittleplanet.skyblock.planet.cmd;

import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commandapi.arguments.LongArgument;
import gg.mylittleplanet.commandapi.arguments.MultiLiteralArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.cmd.arg.PlanetMemberArgument;
import gg.mylittleplanet.skyblock.planet.cmd.arg.PlanetReceivedInviteArgument;
import gg.mylittleplanet.skyblock.planet.cmd.arg.PlanetSentInviteArgument;
import gg.mylittleplanet.skyblock.planet.cmd.arg.PlanetTemplateArgument;
import gg.mylittleplanet.skyblock.planet.cmd.sub.*;
import gg.mylittleplanet.skyblock.planet.cmd.sub.bank.PlanetBankCmdExecutor;
import gg.mylittleplanet.skyblock.planet.cmd.sub.bank.PlanetBankDepositCmdExecutor;
import gg.mylittleplanet.skyblock.planet.cmd.sub.bank.PlanetBankWithdrawCmdExecutor;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import gg.mylittleplanet.toolkit.config.sound.ConfigSound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.apache.commons.lang.WordUtils;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.addDeferredMessageToOfflineMembers;

/**
 * Command for managing planets, including creating, joining, inviting, and leaving planets.
 * This command is registered with the CommandAPI and provides various subcommands for planet management.
 */
@MLPCommand
public class PlanetCommand extends UsageCommandTree {
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();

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
                        new LiteralArgument("warp"),
                        new KnownPlayerNameArgument("player", false)
                                .executesPlayer(new PlanetWarpCmdExecutor())
                )
                .thenNestedWithUsage(
                        new LiteralArgument("invite"),
                        new KnownPlayerNameArgument("player", true)
                                .executesPlayer(new PlanetInviteCmdExecutor())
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
                        // FIXME arg to allow 50k, 1M etc.
                        new LongArgument("amount", 1)
                                .executesPlayer(new PlanetBankWithdrawCmdExecutor())
                )
                .thenNestedWithUsage(
                        new LiteralArgument("bank"),
                        new LiteralArgument("deposit"),
                        // FIXME arg to allow 50k, 1M etc.
                        new LongArgument("amount", 1)
                                .executesPlayer(new PlanetBankDepositCmdExecutor())
                )
                .then(new LiteralArgument("upgrade")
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
                );
    }

    // FIXME move to better place
    public static void notifyMembersAboutBonusPointsPurchase(
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members,
            @NotNull UUID playerId,
            long amount,
            long bonusPoints
    ) {
        final String playerName = PLAYER_MANAGER.getPlayerNameByIdSafe(playerId);

        final Component msg = ColorUtils.color(
                MLPMessages.BONUS_POINTS_PURCHASE_NOTIFY.get(),
                Placeholder.parsed("player", playerName),
                Placeholder.parsed("amount", String.valueOf(amount)),
                Placeholder.parsed("points_left", String.valueOf(bonusPoints))
        );
        final String sound = "planet-bonus-points-purchase-notify";

        members.stream()
                .filter(uuid -> !uuid.equals(playerId))
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(msg);
                    SOUNDS.get(sound).play(onlineMember);
                });

        addDeferredMessageToOfflineMembers(
                members,
                msg,
                sound,
                -1,
                "planet_bonus_points_purchase",
                Map.of(
                        "amount", String.valueOf(amount),
                        "planetId", planetId.toString()
                )
        );
    }

    // FIXME move to better place
    public static void notifyMembersAboutLevelUp(
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members,
            @NotNull PlanetSkillType skillType,
            @NotNull String subtype,
            int newLevel
    ) {
        final Component message = ColorUtils.color(MLPMessages.PLANET_SKILL_LEVEL_UP.get(),
                Placeholder.parsed("level", newLevel + ""),
                Placeholder.parsed("skill", WordUtils.capitalizeFully(skillType.name().replace("_", " "))),
                Placeholder.parsed("type", subtype));

        final String soundName = "planet-skill-level-up";
        final ConfigSound sound = SOUNDS.get(soundName);
        members.stream()
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(message);
                    sound.play(onlineMember);
                });

        addDeferredMessageToOfflineMembers(
                members,
                message,
                soundName,
                -1,
                "planet_skill_level_up",
                Map.of(
                        "skill", skillType.name(),
                        "subtype", subtype,
                        "level", newLevel + "",
                        "planetId", planetId.toString()
                )
        );
    }
}
