package com.planetrealms.skyblock.player.glow;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class GlowColorArgument extends CustomArgument<String, String> {
    public GlowColorArgument() {
        super(new StringArgument("color"), info -> {
            final String id = info.input();
            if (INSTANCE.getGlowColorConfigManager().get(id) == null)
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color("<red>Unknown glow color: " + id));
            return id;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                INSTANCE.getGlowColorConfigManager().getKeys()
        ));
    }
}
