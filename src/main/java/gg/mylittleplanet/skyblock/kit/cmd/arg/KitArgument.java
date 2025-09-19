package gg.mylittleplanet.skyblock.kit.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.kit.config.KitConfig;
import gg.mylittleplanet.skyblock.kit.config.KitConfigManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class KitArgument extends CustomArgument<KitConfig, String> {

    public KitArgument() {
        super(new StringArgument("kit"), info -> {
            final KitConfigManager kitConfigManager = INSTANCE.getKitConfigManager();

            final String kitName = info.input();

            return kitConfigManager.getOrThrow(
                    kitName,
                    () -> {
                        if (info.sender() instanceof Player player)
                            INSTANCE.getSounds().get("kit-name-invalid").play(player);
                        return CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                                MLPMessages.KIT_NAME_INVALID.get(),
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
