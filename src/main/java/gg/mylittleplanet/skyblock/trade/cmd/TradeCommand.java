package gg.mylittleplanet.skyblock.trade.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.OnlinePlayerNameArgument;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.remote.PlayerTradeInfo;
import gg.mylittleplanet.skyblock.trade.requests.TradeRequestManager;
import org.bukkit.entity.Player;

import java.util.UUID;

@MLPCommand
public class TradeCommand extends CommandAPICommand {

    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();
    private final TradeManager tradeManager = MLPSkyblock.INSTANCE.getTradeManager();
    private final TradeRequestManager tradeRequestManager = MLPSkyblock.INSTANCE.getTradeRequestManager();

    public TradeCommand() {
        super("trade");
        this.withSubcommand(new CommandAPICommand("start")
                        .withArguments(
                                new OnlinePlayerNameArgument("player", true)
                        ).executesPlayer(this::onTrade))
                .withSubcommand(new CommandAPICommand("accept")
                        .withArguments(
                                new OnlinePlayerNameArgument("player", true)
                        ).executesPlayer(this::onAccept));
    }

    private void onAccept(Player player, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        if (uuid == null) return;

        final PlayerTradeInfo info = this.tradeRequestManager.getRequest(player, uuid);
        if (info == null) return;

        this.tradeManager.acceptTradeRequest(player, info);
    }

    private void onTrade(Player player, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        if (uuid == null) return;

        this.tradeManager.createTradeRequest(player, uuid);
    }
}
