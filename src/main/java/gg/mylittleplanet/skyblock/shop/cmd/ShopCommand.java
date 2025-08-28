package gg.mylittleplanet.skyblock.shop.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.shop.cmd.arg.ShopArgument;
import gg.mylittleplanet.skyblock.shop.config.ShopConfig;
import gg.mylittleplanet.skyblock.shop.gui.ShopGUI;

@MLPCommand
public class ShopCommand extends CommandAPICommand {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    public ShopCommand() {
        super("shop");

        this.withArguments(new ShopArgument())
                .executesPlayer((sender, args) -> {
                   final ShopConfig shopConfig = (ShopConfig) args.get(0);
                   final MLPPlayer player = playerManager.getFromCache(sender.getUniqueId());

                   new ShopGUI(player, shopConfig).show(sender);
                });
    }
}
