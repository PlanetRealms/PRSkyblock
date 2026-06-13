package com.planetrealms.skyblock.planet.ore_generator.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.planet.ore_generator.type.PlanetOreGeneratorType;
import com.planetrealms.skyblock.planet.ore_generator.type.PlanetOreGeneratorTypeManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

public class PlanetOreGeneratorTypeArgument extends CustomArgument<PlanetOreGeneratorType, String> {
    private static final PlanetOreGeneratorTypeManager TYPE_MANAGER = PRSkyblock.INSTANCE.getPlanetOreGeneratorTypeManager();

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
