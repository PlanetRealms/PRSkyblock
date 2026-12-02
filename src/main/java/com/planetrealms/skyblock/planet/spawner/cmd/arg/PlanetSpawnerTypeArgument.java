package com.planetrealms.skyblock.planet.spawner.cmd.arg;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.planet.spawner.type.PlanetSpawnerType;
import com.planetrealms.toolkit.command.arg.DataMapArgument;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlanetSpawnerTypeArgument extends DataMapArgument<PlanetSpawnerType> {

    public PlanetSpawnerTypeArgument() {
        super("type", INSTANCE.getPlanetSpawnerTypeManager());
    }

    @Override
    protected @NotNull Component getInvalidMessage(@NotNull String input) {
        return ColorUtils.color(
                "<red>Entity spawner not configured: <type>",
                Placeholder.parsed("type", input)
        );
    }
}
