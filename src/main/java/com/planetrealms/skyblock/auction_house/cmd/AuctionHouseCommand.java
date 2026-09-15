package com.planetrealms.skyblock.auction_house.cmd;

import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.auction_house.AuctionHouseManager;
import com.planetrealms.skyblock.auction_house.config.AuctionHouseConfig;
import com.planetrealms.skyblock.auction_house.gui.AuctionCollectionBinGUI;
import com.planetrealms.skyblock.auction_house.gui.AuctionConfirmListingGUI;
import com.planetrealms.skyblock.auction_house.gui.AuctionHistoryGUI;
import com.planetrealms.skyblock.auction_house.gui.AuctionHouseGUI;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.command.arg.FormattedLongArgument;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class AuctionHouseCommand extends PaperUsageCommandTree {

    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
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
        final PRPlayer prPlayer = this.playerManager.getFromCache(player.getUniqueId());
        final String filter = args.getOptionalByClass(0, String.class).orElse(null);

        new AuctionHistoryGUI(prPlayer, filter).show(player);
    }

    private void onFilter(Player player, CommandArguments args) {
        final PRPlayer prPlayer = this.playerManager.getFromCache(player.getUniqueId());
        final String filter = args.getUnchecked(0);

        new AuctionHouseGUI(prPlayer, filter).show(player);
    }

    private void onBin(Player player, CommandArguments args) {
        final PRPlayer prPlayer = this.playerManager.getFromCache(player.getUniqueId());
        new AuctionCollectionBinGUI(prPlayer).show(player);
    }

    private void onMenu(Player player, CommandArguments args) {
        final PRPlayer prPlayer = this.playerManager.getFromCache(player.getUniqueId());
        new AuctionHouseGUI(prPlayer, null).show(player);
    }

    private void onSell(Player player, CommandArguments args) {
        final ItemStack itemStack = player.getInventory().getItemInMainHand();
        if (itemStack.getType().isAir()) {
            player.sendMessage(ColorUtils.color(PRMessages.AUCTION_NO_ITEM.get()));
            return;
        }

        final int max = this.getMaxAuctionSlots(player);
        final PRPlayer prPlayer = this.playerManager.getFromCache(player.getUniqueId());
        if (this.auctionHouseManager.getCurrentAuctions(prPlayer) >= max) {
            player.sendMessage(ColorUtils.color(
                    PRMessages.AUCTION_MAX_REACHED.get(),
                    Placeholder.parsed("max", max + "")
            ));
            return;
        }

        final long money = args.getUnchecked(0);
        if (money <= 0) {
            player.sendMessage(ColorUtils.color(PRMessages.AUCTION_INVALID_PRICE.get()));
            return;
        }

        new AuctionConfirmListingGUI(itemStack, money).show(player);
    }

    private int getMaxAuctionSlots(@NotNull Player player) {
        return PermissionUtils.getAmount(
                player,
                "pr.player.auctions",
                AuctionHouseConfig.DEFAULT_AUCTION_LIMIT.get()
        );
    }
}
