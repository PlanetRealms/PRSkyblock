package gg.mylittleplanet.skyblock.planet.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.toolkit.utils.ColorUtils;

/**
 * Custom argument for specifying a planet template name.
 * This argument checks if the specified template exists in the planet world manager.
 */
public class PlanetTemplateArgument extends CustomArgument<String, String> {

    public PlanetTemplateArgument() {
        super(new StringArgument("template"), info -> {
            final String template = info.currentInput();

            if (MLPSkyblock.INSTANCE.getPlanetWorldManager().getTemplateWorlds().containsKey(template))
                return template;

            throw CustomArgumentException.fromAdventureComponent(
                    ColorUtils.color(MLPMessages.PLANET_TEMPLATE_NOT_FOUND.getValue())
            );
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                MLPSkyblock.INSTANCE.getPlanetWorldManager().getTemplateWorlds().keySet()
        ));
    }
}
