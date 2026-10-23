package com.planetrealms.skyblock.player.glow;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class GlowArgument extends CustomArgument<String, String> {

    public GlowArgument() {
        super(new StringArgument("glow"), info -> {
            final String id = info.input();
            if (INSTANCE.getGlowConfigManager().get(id) == null)
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color("<red>Unknown glow: " + id));
            return id;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                INSTANCE.getGlowConfigManager().getKeys()
        ));
    }
}
