package gg.mylittleplanet.skyblock.planet.member.home.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.member.home.PlanetMemberHome;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class ListHomesCommand extends CommandAPICommand {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final MLPSounds sounds = INSTANCE.getSounds();

    public ListHomesCommand() {
        super("listhomes");

        this.executesPlayer((sender, args) -> {
                    final UUID playerId = sender.getUniqueId();

                    taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                        final MLPPlayer player = playerManager.get(playerId);
                        final UUID planetId = planetManager.getPlanetIdForPlayer(player);

                        final List<PlanetMemberHome> homes = planetManager.getPlayerPlanetHomes(planetId, playerId);

                        if (homes == null || homes.isEmpty()) {
                            sender.sendMessage(ColorUtils.color(
                                    MLPMessages.PLAYER_NO_HOMES.getValue()
                            ));
                            return;
                        }

                        sounds.get("player-home-list").play(sender);
                        listHomes(sender, homes);
                    }));
                });
    }

    public static void listHomes(@NotNull Player player, @NotNull List<@NotNull PlanetMemberHome> homes) {
        final List<Component> homesComponents = new ArrayList<>();
        final String codeEntry = MLPMessages.PLAYER_HOME_LIST_ENTRY.getValue();

        for (PlanetMemberHome home : homes) {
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
