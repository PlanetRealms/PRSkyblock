package com.planetrealms.skyblock.planet.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.config.PRMessages;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Custom argument for specifying a planet template name.
 * This argument checks if the specified template exists in the planet world manager.
 */
public class PlanetTemplateArgument extends CustomArgument<String, String> {

    public PlanetTemplateArgument() {
        super(new StringArgument("template"), info -> {
            final String template = info.currentInput();

            if (INSTANCE.getPlanetWorldManager().getTemplateWorlds().containsKey(template))
                return template;

            throw CustomArgumentException.fromAdventureComponent(
                    ColorUtils.color(PRMessages.PLANET_TEMPLATE_NOT_FOUND.get())
            );
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                INSTANCE.getPlanetWorldManager().getTemplateWorlds().keySet()
        ));
    }
}
