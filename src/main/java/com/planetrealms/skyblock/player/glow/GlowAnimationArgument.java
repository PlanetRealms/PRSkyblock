package com.planetrealms.skyblock.player.glow;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class GlowAnimationArgument extends CustomArgument<String, String> {
    public GlowAnimationArgument() {
        super(new StringArgument("animation"), info -> {
            final String id = info.input();
            if (INSTANCE.getGlowAnimationConfigManager().get(id) == null)
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color("<red>Unknown glow animation: " + id));
            return id;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                INSTANCE.getGlowAnimationConfigManager().getKeys()
        ));
    }
}
