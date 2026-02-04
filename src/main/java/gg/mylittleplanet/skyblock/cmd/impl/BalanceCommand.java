package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class BalanceCommand extends PaperUsageCommandTree {

    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    public BalanceCommand() {
        super("bal");

        this.withAliases("balance")
                .then(
                        new KnownPlayerNameArgument("player", false)
                                .setOptional(true)
                                .executes(this::onBalance)
                );
    }

    private void onBalance(CommandSender sender, CommandArguments args) {
        String targetName = args.getUnchecked(0);
        if (targetName == null) {
            if (sender instanceof Player)
                targetName = sender.getName();
            else {
                sender.sendMessage(ColorUtils.color("<red>Please specify a player.")); // this should only fire when it's the console sending the command
                return;
            }
        }

        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        if (uuid == null) {
            sender.sendMessage(ColorUtils.color(MLPMessages.UNKNOWN_PLAYER.get()));
            return;
        }

        final String finalTargetName = targetName;
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final String balanceFormatted = MLPEconomyType.MONEY.getBalanceFormatted(uuid);
            sender.sendMessage(ColorUtils.color(
                    MLPMessages.BALANCE_COMMAND_OUTPUT.get(),
                    Placeholder.parsed("target", finalTargetName),
                    Placeholder.parsed("balance", balanceFormatted)
            ));
        }));
    }
}
