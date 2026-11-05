package com.planetrealms.skyblock.trade.cmd;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.protocol.trade.ProtocolPlayerTradeInfo;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.cmd.arg.OnlinePlayerNameArgument;
import com.planetrealms.skyblock.trade.TradeManager;
import com.planetrealms.skyblock.trade.request.TradeRequestManager;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class TradeCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TradeManager tradeManager = INSTANCE.getTradeManager();
    private final TradeRequestManager tradeRequestManager = INSTANCE.getTradeRequestManager();

    public TradeCommand() {
        super("trade");

        this.then(
                new OnlinePlayerNameArgument("player", true)
                        .executesPlayer(this::onTrade)
        );
    }

    private void onTrade(Player player, CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
        if (uuid == null) return;

        if (uuid.equals(player.getUniqueId())) {
            player.sendMessage(ColorUtils.color(PRMessages.TYPE_ANOTHER_PLAYER.get()));
            return;
        }

        if (this.tradeManager.isTradeActive(player.getUniqueId())) {
            player.sendMessage(ColorUtils.color(PRMessages.ALREADY_TRADING.get()));
            return;
        }

        final ProtocolPlayerTradeInfo info = this.tradeRequestManager.getRequest(player, uuid);
        if (info == null) {
            player.sendMessage(ColorUtils.color(
                    PRMessages.TRADE_REQUEST_SENT.get(),
                    Placeholder.parsed("player", targetName)
            ));

            this.tradeRequestManager.createTradeRequest(player, uuid)
                    .thenAccept(success -> {
                        if (!success) {
                            player.sendMessage(ColorUtils.color(PRMessages.PLAYER_OFFLINE.get()));
                        }
                    });
            return;
        }

        this.tradeRequestManager.acceptTradeRequest(player, info);
    }
}
