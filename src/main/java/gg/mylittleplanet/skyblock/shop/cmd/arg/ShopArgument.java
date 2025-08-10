package gg.mylittleplanet.skyblock.shop.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.shop.config.ShopConfig;
import gg.mylittleplanet.skyblock.shop.config.ShopConfigManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class ShopArgument extends CustomArgument<ShopConfig, String> {

    public ShopArgument() {
        super(new StringArgument("shop"), info -> {
            if (!(info.sender() instanceof Player player))
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLAYER_COMMAND_ONLY.getValue()
                ));

            final ShopConfigManager shopConfigManager = INSTANCE.getShopConfigManager();

            final String shopName = info.input();

            return shopConfigManager.getOrThrow(
                    shopName,
                    () -> {
                        INSTANCE.getSounds().get("invalid-shop-name").play(player);
                        return CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                                MLPMessages.SHOP_NAME_INVALID.getValue(),
                                Placeholder.parsed("shop_name", shopName)
                        ));
                    }
            );
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                INSTANCE.getShopConfigManager().getKeys())
        );
    }
}
