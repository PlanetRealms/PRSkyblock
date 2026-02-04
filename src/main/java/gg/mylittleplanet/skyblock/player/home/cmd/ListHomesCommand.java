package gg.mylittleplanet.skyblock.player.home.cmd;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.location.LocationData;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.home.PlayerHome;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class ListHomesCommand extends PaperUsageCommandTree {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    public ListHomesCommand() {
        super("listhomes");

        this.executesPlayer((sender, args) -> {
            final UUID playerId = sender.getUniqueId();
            final MLPPlayer player = playerManager.getFromCache(playerId);

            final Set<PlayerHome> homes = player.getHomes();

            if (homes.isEmpty()) {
                sender.sendMessage(ColorUtils.color(
                        MLPMessages.PLAYER_NO_HOMES.get()
                ));
                sounds.get("player-no-homes").play(sender);
                return;
            }

            sounds.get("player-home-list").play(sender);
            sender.sendMessage(ColorUtils.color(
                    MLPMessages.PLAYER_HOME_LIST.get(),
                    Placeholder.component("homes_list", getHomeListEntries(homes))
            ));
        });
    }

    public static Component getHomeListEntries(@NotNull Collection<@NotNull PlayerHome> homes) {
        final List<Component> homesComponents = new ArrayList<>();
        final String codeEntry = MLPMessages.PLAYER_HOME_LIST_ENTRY.get();

        for (PlayerHome home : homes) {
            final LocationData locData = home.getLocationData();
            homesComponents.add(ColorUtils.color(
                    codeEntry,
                    Placeholder.parsed("home_name", home.getName()),
                    Placeholder.parsed("x", String.valueOf(locData.x())),
                    Placeholder.parsed("y", String.valueOf(locData.y())),
                    Placeholder.parsed("z", String.valueOf(locData.z()))
            ));
        }

        return Component.join(JoinConfiguration.newlines(), homesComponents);
    }
}
