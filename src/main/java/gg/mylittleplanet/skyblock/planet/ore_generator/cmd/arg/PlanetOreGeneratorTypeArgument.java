package gg.mylittleplanet.skyblock.planet.ore_generator.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.ore_generator.type.PlanetOreGeneratorType;
import gg.mylittleplanet.skyblock.planet.ore_generator.type.PlanetOreGeneratorTypeManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

public class PlanetOreGeneratorTypeArgument extends CustomArgument<PlanetOreGeneratorType, String> {
    private static final PlanetOreGeneratorTypeManager TYPE_MANAGER = MLPSkyblock.INSTANCE.getPlanetOreGeneratorTypeManager();

    public PlanetOreGeneratorTypeArgument() {
        super(new StringArgument("type"), info -> {
            final PlanetOreGeneratorType oreGeneratorType = TYPE_MANAGER.get(info.input());
            if (oreGeneratorType == null)
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        "<red>Invalid ore generator type: <type>",
                        Placeholder.parsed("type", info.input())
                ));
            return oreGeneratorType;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                TYPE_MANAGER.getKeys()
        ));
    }
}
