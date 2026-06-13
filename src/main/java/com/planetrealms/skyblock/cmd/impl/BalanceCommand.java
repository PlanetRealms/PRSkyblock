package com.planetrealms.skyblock.cmd.impl;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class BalanceCommand extends PaperUsageCommandTree {

    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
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
            sender.sendMessage(ColorUtils.color(PRMessages.UNKNOWN_PLAYER.get()));
            return;
        }

        final String finalTargetName = targetName;
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final String balanceFormatted = PREconomyType.MONEY.getBalanceFormatted(uuid);
            sender.sendMessage(ColorUtils.color(
                    PRMessages.BALANCE_COMMAND_OUTPUT.get(),
                    Placeholder.parsed("target", finalTargetName),
                    Placeholder.parsed("balance", balanceFormatted)
            ));
        }));
    }
}
