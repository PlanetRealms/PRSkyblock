package gg.mylittleplanet.skyblock.shop.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.shop.config.ShopConfigManager;

@MLPCommand
public class AdminShopCommand extends CommandAPICommand {
    private final ShopConfigManager shopConfigManager = MLPSkyblock.INSTANCE.getShopConfigManager();

    public AdminShopCommand() {
        super("adminshop");

        this.withPermission("mlp.admin.command.adminshop")
                .withSubcommand(new CommandAPICommand("reload")
                        .executesPlayer((sender, args) -> {
                            shopConfigManager.clear();
                            shopConfigManager.loadFilesAction();
                        })
                );
    }
}
