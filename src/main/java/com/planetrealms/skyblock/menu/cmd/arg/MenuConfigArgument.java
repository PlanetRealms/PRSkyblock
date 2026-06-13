package com.planetrealms.skyblock.menu.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.menu.config.MenuConfig;
import com.planetrealms.skyblock.menu.config.MenuConfigManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class MenuConfigArgument extends CustomArgument<MenuConfig, String> {

    public MenuConfigArgument() {
        super(new StringArgument("menu"), info -> {
            final MenuConfigManager menuConfigManager = INSTANCE.getMenuConfigManager();

            final String menuName = info.input();

            return menuConfigManager.getOrThrow(
                    menuName,
                    () -> CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                            PRMessages.MENU_NAME_INVALID.get(),
                            Placeholder.parsed("menu", menuName)
                    ))
            );
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                INSTANCE.getMenuConfigManager().getKeys()
        ));
    }
}
