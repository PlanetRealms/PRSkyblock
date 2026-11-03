package com.planetrealms.skyblock.kit.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.kit.config.KitConfig;
import com.planetrealms.skyblock.kit.config.KitConfigManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class KitArgument extends CustomArgument<KitConfig, String> {

    public KitArgument() {
        super(new StringArgument("kit"), info -> {
            final KitConfigManager kitConfigManager = INSTANCE.getKitConfigManager();

            final String kitName = info.input();

            // FIXME we have done this so many times that at this point we could make this an abstract class that extends CustomArgument and takes a ConfigManager as a parameter
            return kitConfigManager.getOrThrow(
                    kitName,
                    () -> {
                        if (info.sender() instanceof Player player)
                            INSTANCE.getSounds().get("kit-name-invalid").play(player);
                        return CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                                PRMessages.KIT_NAME_INVALID.get(),
                                Placeholder.parsed("kit_name", kitName)
                        ));
                    }
            );
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                INSTANCE.getKitConfigManager().getKeys()
        ));
    }
}
