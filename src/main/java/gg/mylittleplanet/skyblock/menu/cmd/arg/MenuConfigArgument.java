package gg.mylittleplanet.skyblock.menu.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.menu.config.MenuConfig;
import gg.mylittleplanet.skyblock.menu.config.MenuConfigManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class MenuConfigArgument extends CustomArgument<MenuConfig, String> {

    public MenuConfigArgument() {
        super(new StringArgument("menu"), info -> {
            final MenuConfigManager menuConfigManager = INSTANCE.getMenuConfigManager();

            final String menuName = info.input();

            return menuConfigManager.getOrThrow(
                    menuName,
                    () -> CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                            MLPMessages.MENU_NAME_INVALID.get(),
                            Placeholder.parsed("menu", menuName)
                    ))
            );
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                INSTANCE.getMenuConfigManager().getKeys()
        ));
    }
}
