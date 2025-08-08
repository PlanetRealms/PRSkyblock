package gg.mylittleplanet.skyblock.auction_house.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.LongArgument;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseItem;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseManager;
import gg.mylittleplanet.skyblock.auction_house.gui.AuctionHouseGUI;
import gg.mylittleplanet.skyblock.config.MLPConfig;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@MLPCommand
public class AuctionHouseCommand extends CommandAPICommand {

    private final AuctionHouseManager auctionHouseManager = MLPSkyblock.INSTANCE.getAuctionHouseManager();

    public AuctionHouseCommand() {
        super("ah");
        this.executesPlayer(this::onMenu)
                .withSubcommand(new CommandAPICommand("sell")
                .withArguments(
                        new LongArgument("price", 0)
                ).executesPlayer(this::onSell));
    }

    private void onMenu(Player player, CommandArguments args) {
        final MLPPlayer mlpPlayer = MLPSkyblock.INSTANCE.getPlayerManager().get(player.getUniqueId());
        new AuctionHouseGUI(mlpPlayer).show(player);
    }

    private void onSell(Player player, CommandArguments args) {
        final ItemStack itemStack = player.getInventory().getItemInMainHand();
        if (itemStack.getType().isAir()) {
            player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_NO_ITEM.getValue()));
            return;
        }

        final long money = args.getUnchecked(0);

        final AuctionHouseItem item = new AuctionHouseItem(
                this.getRandomId(),
                player.getUniqueId(),
                money,
                itemStack,
                System.currentTimeMillis() + MLPConfig.Auctions.EXPIRE_TIME.getValue()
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
}
