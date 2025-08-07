package gg.mylittleplanet.skyblock.auctionhouse.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.LongArgument;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.auctionhouse.AuctionHouseItem;
import gg.mylittleplanet.skyblock.auctionhouse.AuctionHouseManager;
import gg.mylittleplanet.skyblock.auctionhouse.gui.AuctionHouseGUI;
import gg.mylittleplanet.skyblock.config.MLPConfig;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.Material;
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
        new AuctionHouseGUI().show(player);
    }

    private void onSell(Player player, CommandArguments args) {
        final ItemStack itemStack = player.getInventory().getItemInMainHand();
        if (itemStack.getType() == Material.AIR) {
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
        MLPSkyblock.INSTANCE.getAuctionHouseManager().addItem(item);
    }

    private @NotNull UUID getRandomId() {
        final UUID uuid = UUID.randomUUID();
        if (this.auctionHouseManager.has(uuid)) return this.getRandomId();

        return uuid;
    }
}
