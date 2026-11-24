package com.planetrealms.skyblock.planet.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Argument for region IDs on the player's planet with tab completion.
 */
@NotNullByDefault
public final class PlanetRegionArgument extends StringArgument {

    public PlanetRegionArgument() {
        super("regionId");

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info -> {
            if (!(info.sender() instanceof Player player))
                return List.of();

            final UUID planetId = INSTANCE.getPlayerManager().getPlanetIdForPlayer(player.getUniqueId());
            final RemotePlanetData data = INSTANCE.getRemotePlanetManager().getPlanetDataByPlanetId(planetId, false);
            if (data == null)
                return List.of();

            return data.getPlanetConfig().regionsConfig().getRegions().keySet().stream()
                    .sorted()
                    .toList();
        }));
    }
}
