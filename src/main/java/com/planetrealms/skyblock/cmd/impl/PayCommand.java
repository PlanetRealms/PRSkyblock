package com.planetrealms.skyblock.cmd.impl;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.economy.context.PaymentEconomyContext;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.toolkit.command.arg.FormattedLongArgument;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class PayCommand extends PaperUsageCommandTree {

    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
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
            player.sendMessage(ColorUtils.color(PRMessages.POSITIVE_NUMBER.get()));
            return;
        }

        final PRPlayer PRPlayer = this.playerManager.getFromCache(player.getUniqueId());
        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        if (uuid == null) {
            player.sendMessage(ColorUtils.color(PRMessages.UNKNOWN_PLAYER.get()));
            return;
        }

        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final RemotePlayerData remotePlayerData = this.playerManager.getRemotePlayerData(uuid, true);
            if (remotePlayerData == null) return;

            if (!remotePlayerData.isPaymentsEnabled()) {
                player.sendMessage(ColorUtils.color(PRMessages.PAYMENTS_DISABLED_BY_PLAYER.get()));
                return;
            }

            final PREconomyType economyType = PREconomyType.MONEY;

            if (PRPlayer.getCurrency(economyType) < amount) {
                player.sendMessage(ColorUtils.color(PRMessages.NOT_ENOUGH_MONEY_TO_PAY.get()));
                return;
            }

            final PaymentEconomyContext context = new PaymentEconomyContext(player.getUniqueId());
            economyType.deposit(uuid, context, amount);
            player.sendMessage(ColorUtils.color(
                    PRMessages.PAYMENT_SENT.get(),
                    Placeholder.parsed("player", targetName),
                    Placeholder.parsed("amount", INSTANCE.getCompactNumberFormat().format(amount))
            ));
        }));
    }
}
