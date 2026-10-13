package com.planetrealms.skyblock.planet.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.data.PlanetData;
import org.bukkit.entity.Player;

import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/** Region ID argument limited to regions currently available for unlocking. */
public final class UnlockablePlanetRegionArgument extends CustomArgument<String, String> {
    public UnlockablePlanetRegionArgument() {
        super(new StringArgument("regionId"), info -> {
            if (!(info.sender() instanceof Player player))
                throw CustomArgumentException.fromAdventureComponent(
                        ColorUtils.color(PRMessages.PLAYER_COMMAND_ONLY.get())
                );

            final String regionId = info.currentInput();
            final PlanetInstance instance = INSTANCE.getPlanetManager()
                    .getInstanceFromWorld(player.getWorld().getName());
            if (instance == null)
                throw CustomArgumentException.fromAdventureComponent(
                        ColorUtils.color("<red>Enter a loaded planet world first.")
                );

            final PlanetData data = instance.getPlanetData();
            if (data.getPlanetConfig().regions().canUnlock(data.getUnlockedRegions(), regionId))
                return regionId;

            throw CustomArgumentException.fromAdventureComponent(
                    ColorUtils.color("<red>Region cannot currently be unlocked: <white>" + regionId)
            );
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info -> {
            if (!(info.sender() instanceof Player player))
                return List.of();

            final PlanetInstance instance = INSTANCE.getPlanetManager()
                    .getInstanceFromWorld(player.getWorld().getName());
            if (instance == null)
                return List.of();

            final PlanetData data = instance.getPlanetData();
            final var regions = data.getPlanetConfig().regions();
            return regions.regions().keySet().stream()
                    .filter(regionId -> regions.canUnlock(data.getUnlockedRegions(), regionId))
                    .sorted()
                    .toList();
        }));
    }
}
