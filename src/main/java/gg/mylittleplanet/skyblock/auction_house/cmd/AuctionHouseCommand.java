package gg.mylittleplanet.skyblock.auction_house.cmd;

import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseManager;
import gg.mylittleplanet.skyblock.auction_house.config.AuctionHouseConfig;
import gg.mylittleplanet.skyblock.auction_house.gui.AuctionCollectionBinGUI;
import gg.mylittleplanet.skyblock.auction_house.gui.AuctionConfirmListingGUI;
import gg.mylittleplanet.skyblock.auction_house.gui.AuctionHistoryGUI;
import gg.mylittleplanet.skyblock.auction_house.gui.AuctionHouseGUI;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.command.arg.FormattedLongArgument;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import gg.mylittleplanet.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class AuctionHouseCommand extends PaperUsageCommandTree {

    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final AuctionHouseManager auctionHouseManager = INSTANCE.getAuctionHouseManager();

    public AuctionHouseCommand() {
        super("ah");
        this.executesPlayer(this::onMenu)
                .thenNestedWithUsage(
                        new LiteralArgument("sell"),
                        new FormattedLongArgument("price")
                                .executesPlayer(this::onSell)
                )
                .then(new LiteralArgument("bin")
                        .executesPlayer(this::onBin)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("search"),
                        new StringArgument("filter")
                                .executesPlayer(this::onFilter)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("history"),
                        new StringArgument("filter")
                                .setOptional(true)
                                .executesPlayer(this::onHistory)
                );
    }

    private void onHistory(Player player, CommandArguments args) {
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        final String filter = args.getOptionalByClass(0, String.class).orElse(null);

        new AuctionHistoryGUI(mlpPlayer, filter).show(player);
    }

    private void onFilter(Player player, CommandArguments args) {
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        final String filter = args.getUnchecked(0);

        new AuctionHouseGUI(mlpPlayer, filter).show(player);
    }

    private void onBin(Player player, CommandArguments args) {
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        new AuctionCollectionBinGUI(mlpPlayer).show(player);
    }

    private void onMenu(Player player, CommandArguments args) {
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        new AuctionHouseGUI(mlpPlayer, null).show(player);
    }

    private void onSell(Player player, CommandArguments args) {
        final ItemStack itemStack = player.getInventory().getItemInMainHand();
        if (itemStack.getType().isAir()) {
            player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_NO_ITEM.get()));
            return;
        }

        final int max = this.getMaxAuctionSlots(player);
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        if (this.auctionHouseManager.getCurrentAuctions(mlpPlayer) >= max) {
            player.sendMessage(ColorUtils.color(
                    MLPMessages.AUCTION_MAX_REACHED.get(),
                    Placeholder.parsed("max", max + "")
            ));
            return;
        }

        final long money = args.getUnchecked(0);
        if (money <= 0) {
            player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_INVALID_PRICE.get()));
            return;
        }

        new AuctionConfirmListingGUI(itemStack, money).show(player);
    }

    private int getMaxAuctionSlots(@NotNull Player player) {
        return PermissionUtils.getAmount(
                player,
                "mlp.player.auctions",
                AuctionHouseConfig.DEFAULT_AUCTION_LIMIT.get()
        );
    }
}
