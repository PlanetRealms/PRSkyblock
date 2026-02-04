package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.economy.context.PaymentEconomyContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.toolkit.command.arg.FormattedLongArgument;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class PayCommand extends PaperUsageCommandTree {

    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    public PayCommand() {
        super("pay");
        this.thenNestedWithUsage(
                new KnownPlayerNameArgument("player", false),
                new FormattedLongArgument("money")
                        .executesPlayer(this::onPay)
        );
    }

    private void onPay(Player player, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final long amount = args.getUnchecked(1);
        if (amount <= 0) {
            player.sendMessage(ColorUtils.color(MLPMessages.POSITIVE_NUMBER.get()));
            return;
        }

        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        if (uuid == null) {
            player.sendMessage(ColorUtils.color(MLPMessages.UNKNOWN_PLAYER.get()));
            return;
        }

        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final RemotePlayerData remotePlayerData = this.playerManager.getRemotePlayerData(uuid, true);
            if (remotePlayerData == null) return;

            if (!remotePlayerData.isPaymentsEnabled()) {
                player.sendMessage(ColorUtils.color(MLPMessages.PAYMENTS_DISABLED_BY_PLAYER.get()));
                return;
            }

            final MLPEconomyType economyType = MLPEconomyType.MONEY;

            if (mlpPlayer.getCurrency(economyType) < amount) {
                player.sendMessage(ColorUtils.color(MLPMessages.NOT_ENOUGH_MONEY_TO_PAY.get()));
                return;
            }

            final PaymentEconomyContext context = new PaymentEconomyContext(player.getUniqueId());
            economyType.deposit(uuid, context, amount);
            player.sendMessage(ColorUtils.color(
                    MLPMessages.PAYMENT_SENT.get(),
                    Placeholder.parsed("player", targetName),
                    Placeholder.parsed("amount", INSTANCE.getCompactNumberFormat().format(amount))
            ));
        }));
    }
}
