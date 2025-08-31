package gg.mylittleplanet.skyblock.auction_house.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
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
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import gg.mylittleplanet.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class AuctionHouseCommand extends CommandAPICommand {

    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final AuctionHouseManager auctionHouseManager = INSTANCE.getAuctionHouseManager();

    public AuctionHouseCommand() {
        super("ah");
        this.executesPlayer(this::onMenu)
                .withSubcommand(new CommandAPICommand("sell")
                        .withArguments(
                                new FormattedLongArgument("price")
                        )
                        .executesPlayer(this::onSell)
                )
                .withSubcommand(new CommandAPICommand("bin")
                        .executesPlayer(this::onBin)
                )
                .withSubcommand(new CommandAPICommand("search")
                        .withArguments(
                                new StringArgument("filter")
                        )
                        .executesPlayer(this::onFilter)
                )
                .withSubcommand(new CommandAPICommand("history")
                        .withOptionalArguments(
                                new StringArgument("filter")
                        )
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
            player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_NO_ITEM.getValue()));
            return;
        }

        final int max = this.getMaxAuctionSlots(player);
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        if (this.auctionHouseManager.getCurrentAuctions(mlpPlayer) >= max) {
            player.sendMessage(ColorUtils.color(
                    MLPMessages.AUCTION_MAX_REACHED.getValue(),
                    Placeholder.parsed("max", max + "")
            ));
            return;
        }

        final long money = args.getUnchecked(0);
        if (money <= 0) {
            player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_INVALID_PRICE.getValue()));
            return;
        }

        new AuctionConfirmListingGUI(itemStack, money).show(player);
    }

    private int getMaxAuctionSlots(@NotNull Player player) {
        return PermissionUtils.getAmount(
                player,
                "mlp.player.auctions",
                AuctionHouseConfig.DEFAULT_AUCTION_LIMIT.getValue()
        );
    }
}
