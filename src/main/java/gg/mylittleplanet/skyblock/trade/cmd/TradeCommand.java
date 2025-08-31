package gg.mylittleplanet.skyblock.trade.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.OnlinePlayerNameArgument;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.remote.PlayerTradeInfo;
import gg.mylittleplanet.skyblock.trade.request.TradeRequestManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class TradeCommand extends CommandAPICommand {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TradeManager tradeManager = INSTANCE.getTradeManager();
    private final TradeRequestManager tradeRequestManager = INSTANCE.getTradeRequestManager();

    public TradeCommand() {
        super("trade");
        this.withSubcommand(new CommandAPICommand("start")
                        .withArguments(
                                new OnlinePlayerNameArgument("player", true)
                        )
                        .executesPlayer(this::onTrade)
                )
                .withSubcommand(new CommandAPICommand("accept")
                        .withArguments(
                                new OnlinePlayerNameArgument("player", true)
                        )
                        .executesPlayer(this::onAccept)
                );
    }

    private void onAccept(Player player, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        if (uuid == null) return;

        if (this.tradeManager.has(player.getUniqueId())) {
            player.sendMessage(ColorUtils.color(MLPMessages.ALREADY_TRADING.getValue()));
            return;
        }

        final PlayerTradeInfo info = this.tradeRequestManager.getRequest(player, uuid);
        if (info == null) return;

        this.tradeRequestManager.acceptTradeRequest(player, info);
    }

    private void onTrade(Player player, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        if (uuid == null) return;

        if (uuid.equals(player.getUniqueId())) {
            player.sendMessage(ColorUtils.color(MLPMessages.TYPE_ANOTHER_PLAYER.getValue()));
            return;
        }

        player.sendMessage(ColorUtils.color(
                MLPMessages.TRADE_REQUEST_SENT.getValue(),
                Placeholder.parsed("player", targetName)
        ));
        this.tradeRequestManager.createTradeRequest(player, uuid);
    }
}
