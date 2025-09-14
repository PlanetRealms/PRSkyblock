package gg.mylittleplanet.skyblock.planet.spawners.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.spawners.type.PlanetSpawnerType;
import gg.mylittleplanet.skyblock.planet.spawners.type.PlanetSpawnerTypeManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

public class PlanetSpawnerTypeArgument extends CustomArgument<PlanetSpawnerType, String> {
    private static final PlanetSpawnerTypeManager TYPE_MANAGER = MLPSkyblock.INSTANCE.getPlanetSpawnerTypeManager();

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
