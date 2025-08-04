package gg.mylittleplanet.skyblock.planet.home.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.home.PlayerPlanetHome;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@MLPCommand
public class ListHomesCommand extends CommandAPICommand {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = MLPSkyblock.INSTANCE.getPlanetManager();

    public ListHomesCommand() {
        super("listhomes");

        this.executesPlayer((sender, args) -> {
                    final UUID playerId = sender.getUniqueId();

                    // FIXME do async
                    final MLPPlayer player = playerManager.get(playerId);
                    final UUID planetId = planetManager.getPlanetIdForPlayer(player);

                    final List<PlayerPlanetHome> homes = planetManager.getPlayerPlanetHomes(planetId, playerId);
                    listHomes(sender, homes);
                });
    }

    public static void listHomes(@NotNull Player player, @NotNull List<@NotNull PlayerPlanetHome> homes) {
        final List<Component> homesComponents = new ArrayList<>();
        final String codeEntry = MLPMessages.PLAYER_HOME_LIST_ENTRY.getValue();

        for (PlayerPlanetHome home : homes) {
            final LocationData locData = home.getLocationData();
            homesComponents.add(ColorUtils.color(
                    codeEntry,
                    Placeholder.parsed("home_name", home.getName()),
                    Placeholder.parsed("x", String.valueOf(locData.x())),
                    Placeholder.parsed("y", String.valueOf(locData.y())),
                    Placeholder.parsed("z", String.valueOf(locData.z()))
            ));
        }

        final Component joinedCodeEntries = Component.join(JoinConfiguration.newlines(), homesComponents);

        final Component finalMsg = ColorUtils.color(
                MLPMessages.PLAYER_HOME_LIST.getValue(),
                Placeholder.component("homes_list", joinedCodeEntries)
        );
        player.sendMessage(finalMsg);
    }
}
