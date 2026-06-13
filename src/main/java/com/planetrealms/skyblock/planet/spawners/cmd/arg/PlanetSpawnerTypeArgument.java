package com.planetrealms.skyblock.planet.spawners.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.planet.spawners.type.PlanetSpawnerType;
import com.planetrealms.skyblock.planet.spawners.type.PlanetSpawnerTypeManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

public class PlanetSpawnerTypeArgument extends CustomArgument<PlanetSpawnerType, String> {
    private static final PlanetSpawnerTypeManager TYPE_MANAGER = PRSkyblock.INSTANCE.getPlanetSpawnerTypeManager();

    public PlanetSpawnerTypeArgument() {
        super(new StringArgument("type"), info -> {
            final String input = info.input();

            final PlanetSpawnerType spawnerType = TYPE_MANAGER.get(input);
            if (spawnerType == null)
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        "<red>Entity spawner not configured: <type>",
                        Placeholder.parsed("type", info.input())
                ));

            return spawnerType;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                TYPE_MANAGER.getKeys()
        ));
    }
}
