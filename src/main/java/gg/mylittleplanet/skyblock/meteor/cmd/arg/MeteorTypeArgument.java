package gg.mylittleplanet.skyblock.meteor.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.meteor.type.MeteorType;
import gg.mylittleplanet.skyblock.meteor.type.MeteorTypeManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.Nullable;

public class MeteorTypeArgument extends CustomArgument<MeteorType, String> {
    private static final MeteorTypeManager TYPE_MANAGER = MLPSkyblock.INSTANCE.getMeteorTypeManager();

    public MeteorTypeArgument() {
        super(new StringArgument("type"), info -> {
            final @Nullable MeteorType meteorType = TYPE_MANAGER.get(info.input());
            if (meteorType == null)
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        "<red>Invalid meteor type: <type>",
                        Placeholder.parsed("type", info.input())
                ));
            return meteorType;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                TYPE_MANAGER.getKeys()
        ));
    }
}
