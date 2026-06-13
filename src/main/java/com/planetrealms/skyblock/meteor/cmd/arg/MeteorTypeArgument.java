package com.planetrealms.skyblock.meteor.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.meteor.type.MeteorType;
import com.planetrealms.skyblock.meteor.type.MeteorTypeManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.Nullable;

public class MeteorTypeArgument extends CustomArgument<MeteorType, String> {
    private static final MeteorTypeManager TYPE_MANAGER = PRSkyblock.INSTANCE.getMeteorTypeManager();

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
