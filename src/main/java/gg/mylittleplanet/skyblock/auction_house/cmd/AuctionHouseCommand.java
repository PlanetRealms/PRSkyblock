package gg.mylittleplanet.skyblock.auction_house.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseItem;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseManager;
import gg.mylittleplanet.skyblock.auction_house.config.AuctionHouseConfig;
import gg.mylittleplanet.skyblock.auction_house.gui.AuctionHistoryGUI;
import gg.mylittleplanet.skyblock.auction_house.gui.AuctionHouseGUI;
import gg.mylittleplanet.skyblock.auction_house.gui.CollectionBinGUI;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import gg.mylittleplanet.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@MLPCommand
public class AuctionHouseCommand extends CommandAPICommand {

    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();
    private final AuctionHouseManager auctionHouseManager = MLPSkyblock.INSTANCE.getAuctionHouseManager();

    public AuctionHouseCommand() {
        super("ah");
        this.executesPlayer(this::onMenu)
                .withSubcommand(new CommandAPICommand("sell")
                        .withArguments(
                                new StringArgument("price")
                        ).executesPlayer(this::onSell))
                .withSubcommand(new CommandAPICommand("bin")
                        .executesPlayer(this::onBin))
                .withSubcommand(new CommandAPICommand("search")
                        .withArguments(
                                new StringArgument("filter")
                        ).executesPlayer(this::onFilter))
                .withSubcommand(new CommandAPICommand("history")
                        .withOptionalArguments(
                                new StringArgument("filter")
                        ).executesPlayer(this::onHistory));
    }

    private void onHistory(Player player, CommandArguments args) {
        final MLPPlayer mlpPlayer = this.playerManager.get(player.getUniqueId());
        final String filter = args.getOptionalByClass(0, String.class).orElse(null);

        new AuctionHistoryGUI(mlpPlayer, filter).show(player);
     }

    private void onFilter(Player player, CommandArguments args) {
        final MLPPlayer mlpPlayer = this.playerManager.get(player.getUniqueId());
        final String filter = args.getUnchecked(0);

        new AuctionHouseGUI(mlpPlayer, filter).show(player);
    }

    private void onBin(Player player, CommandArguments args) {
        final MLPPlayer mlpPlayer = this.playerManager.get(player.getUniqueId());
        new CollectionBinGUI(mlpPlayer).show(player);
    }

    private void onMenu(Player player, CommandArguments args) {
        final MLPPlayer mlpPlayer = this.playerManager.get(player.getUniqueId());
        new AuctionHouseGUI(mlpPlayer, null).show(player);
    }

    private void onSell(Player player, CommandArguments args) {
        final ItemStack itemStack = player.getInventory().getItemInMainHand();
        if (itemStack.getType().isAir()) {
            player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_NO_ITEM.getValue()));
            return;
        }

        final int max = this.getMaxAuctionSlots(player);
        final MLPPlayer mlpPlayer = this.playerManager.get(player.getUniqueId());
        if (this.auctionHouseManager.getCurrentAuctions(mlpPlayer) >= max) {
            player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_MAX_REACHED.getValue(), Placeholder.parsed("max", max + "")));
            return;
        }

        final long money = this.parseMoney(args.getUnchecked(0));
        if (money <= 0) {
            player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_INVALID_PRICE.getValue()));
            return;
        }

        final AuctionHouseItem item = new AuctionHouseItem(
                this.getRandomId(),
                player.getUniqueId(),
                money,
                itemStack,
                System.currentTimeMillis() + AuctionHouseConfig.EXPIRE_TIME.getValue()
        );

        player.getInventory().setItemInMainHand(null);
        this.auctionHouseManager.addItem(item);
        player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_CREATED.getValue(),
                Placeholder.parsed("price", item.getFormattedPrice())));
    }

    private @NotNull UUID getRandomId() {
        UUID uuid = UUID.randomUUID();
        while (this.auctionHouseManager.has(uuid))
            uuid = UUID.randomUUID();

        return uuid;
    }

    private int getMaxAuctionSlots(@NotNull Player player) {
        return PermissionUtils.getAmount(player, "mlp.player.auctions", AuctionHouseConfig.DEFAULT_AUCTION_LIMIT.getValue());
    }

    private long parseMoney(@NotNull String value) {
        // try parsing it as a long first
        long amount;
        try {
            amount = Long.parseLong(value);
        } catch (Exception exception) {
            try {
                long multiplier = 1L;
                String lowerCaseValue = value.toLowerCase();

                if (lowerCaseValue.endsWith("k")) multiplier = 1000L;
                if (lowerCaseValue.endsWith("m")) multiplier = 1000000L;
                if (lowerCaseValue.endsWith("b")) multiplier = 1000000000L;
                if (lowerCaseValue.endsWith("t")) multiplier = 1000000000000L;
                if (lowerCaseValue.endsWith("q")) multiplier = 1000000000000000L;

                amount = (long)Double.parseDouble(value.substring(0, value.length() - 1)) * multiplier;
            }catch (Exception e) {
                return 0L;
            }
        }

        return amount;
    }
}
