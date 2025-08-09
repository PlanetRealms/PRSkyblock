package gg.mylittleplanet.skyblock.shop.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.skyblock.shop.config.ShopConfig;
import gg.mylittleplanet.skyblock.shop.config.ShopConfigManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class ShopArgument extends CustomArgument<ShopConfig, String> {

    public ShopArgument() {
        super(new StringArgument("shop"), info -> {
            final ShopConfigManager shopConfigManager = INSTANCE.getShopConfigManager();

            final String shopName = info.input();

            return shopConfigManager.getOrThrow(
                    shopName,
                    () -> CustomArgumentException.fromAdventureComponent(ColorUtils.color("FIXME make configurable"))
            );
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                INSTANCE.getShopConfigManager().getKeys())
        );
    }
}
